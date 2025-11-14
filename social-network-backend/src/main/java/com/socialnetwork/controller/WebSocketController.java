package com.socialnetwork.controller;

import com.socialnetwork.model.ChatMessage;
import com.socialnetwork.model.User;
import com.socialnetwork.service.ChatService;
import com.socialnetwork.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
public class WebSocketController {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private UserService userService;
    
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload Map<String, Object> chatMessage, Principal principal) {
        try {
            String senderUsername = principal.getName();
            User sender = userService.findByUsername(senderUsername).orElse(null);
            
            if (sender == null) {
                return;
            }
            
            Long receiverId = Long.valueOf(chatMessage.get("receiverId").toString());
            String content = (String) chatMessage.get("content");
            
            User receiver = userService.findById(receiverId).orElse(null);
            if (receiver == null) {
                return;
            }
            
            ChatMessage message = chatService.sendMessage(sender, receiver, content);
            
            // Enviar confirmação para o remetente
            messagingTemplate.convertAndSendToUser(
                sender.getUsername(),
                "/queue/message-sent",
                message
            );
            
        } catch (Exception e) {
            // Log error
            System.err.println("Erro ao processar mensagem WebSocket: " + e.getMessage());
        }
    }
    
    @MessageMapping("/chat.addUser")
    public void addUser(@Payload Map<String, String> chatMessage,
                       SimpMessageHeaderAccessor headerAccessor, Principal principal) {
        // Adicionar username na sessão WebSocket
        String username = principal.getName();
        headerAccessor.getSessionAttributes().put("username", username);
        
        // Notificar que o usuário se conectou
        messagingTemplate.convertAndSend("/topic/public", Map.of(
            "type", "JOIN",
            "sender", username,
            "content", username + " entrou no chat!"
        ));
    }
    
    @MessageMapping("/typing")
    public void handleTyping(@Payload Map<String, Object> typingMessage, Principal principal) {
        try {
            String senderUsername = principal.getName();
            Long receiverId = Long.valueOf(typingMessage.get("receiverId").toString());
            boolean isTyping = (Boolean) typingMessage.get("isTyping");
            
            User receiver = userService.findById(receiverId).orElse(null);
            if (receiver == null) {
                return;
            }
            
            // Enviar notificação de digitação para o destinatário
            messagingTemplate.convertAndSendToUser(
                receiver.getUsername(),
                "/queue/typing",
                Map.of(
                    "senderUsername", senderUsername,
                    "isTyping", isTyping
                )
            );
            
        } catch (Exception e) {
            System.err.println("Erro ao processar notificação de digitação: " + e.getMessage());
        }
    }
    
    @MessageMapping("/user.status")
    public void updateUserStatus(@Payload Map<String, String> statusMessage, Principal principal) {
        try {
            String username = principal.getName();
            String status = statusMessage.get("status"); // online, offline, away
            
            // Broadcast status para todos os usuários conectados
            messagingTemplate.convertAndSend("/topic/user-status", Map.of(
                "username", username,
                "status", status
            ));
            
        } catch (Exception e) {
            System.err.println("Erro ao atualizar status do usuário: " + e.getMessage());
        }
    }
}