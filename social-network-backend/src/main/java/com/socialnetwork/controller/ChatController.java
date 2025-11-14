package com.socialnetwork.controller;

import com.socialnetwork.dto.MessageResponse;
import com.socialnetwork.model.ChatMessage;
import com.socialnetwork.model.User;
import com.socialnetwork.service.ChatService;
import com.socialnetwork.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ChatController {
    
    @Autowired
    private ChatService chatService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/send/{receiverId}")
    public ResponseEntity<?> sendMessage(@PathVariable Long receiverId, 
                                       @RequestBody Map<String, String> request,
                                       Authentication authentication) {
        try {
            User sender = (User) authentication.getPrincipal();
            User receiver = userService.findById(receiverId).orElse(null);
            
            if (receiver == null) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Usuário destinatário não encontrado"));
            }
            
            String content = request.get("content");
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Conteúdo da mensagem não pode estar vazio"));
            }
            
            ChatMessage message = chatService.sendMessage(sender, receiver, content.trim());
            return ResponseEntity.ok(message);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao enviar mensagem: " + e.getMessage()));
        }
    }
    
    @GetMapping("/conversation/{userId}")
    public ResponseEntity<?> getConversation(@PathVariable Long userId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            User otherUser = userService.findById(userId).orElse(null);
            
            if (otherUser == null) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Usuário não encontrado"));
            }
            
            List<ChatMessage> messages = chatService.getConversation(
                currentUser.getId(), 
                otherUser.getId(), 
                currentUser, 
                otherUser
            );
            
            return ResponseEntity.ok(messages);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao buscar conversação: " + e.getMessage()));
        }
    }
    
    @GetMapping("/conversations")
    public ResponseEntity<?> getConversations(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<User> users = chatService.getUsersInConversation(currentUser);
            return ResponseEntity.ok(users);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao buscar conversações: " + e.getMessage()));
        }
    }
    
    @GetMapping("/unread")
    public ResponseEntity<?> getUnreadMessages(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<ChatMessage> unreadMessages = chatService.getUnreadMessages(currentUser);
            return ResponseEntity.ok(unreadMessages);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao buscar mensagens não lidas: " + e.getMessage()));
        }
    }
    
    @GetMapping("/unread/count")
    public ResponseEntity<?> getUnreadMessageCount(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long count = chatService.getUnreadMessageCount(currentUser);
            return ResponseEntity.ok(Map.of("count", count));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao contar mensagens não lidas: " + e.getMessage()));
        }
    }
    
    @PutMapping("/mark-read/{messageId}")
    public ResponseEntity<?> markMessageAsRead(@PathVariable Long messageId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            ChatMessage message = chatService.markAsRead(messageId, currentUser);
            
            if (message == null) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Mensagem não encontrada ou não pertence ao usuário"));
            }
            
            return ResponseEntity.ok(message);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao marcar mensagem como lida: " + e.getMessage()));
        }
    }
}