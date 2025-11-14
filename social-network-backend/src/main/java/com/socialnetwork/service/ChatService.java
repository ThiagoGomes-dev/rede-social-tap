package com.socialnetwork.service;

import com.socialnetwork.model.ChatMessage;
import com.socialnetwork.model.User;
import com.socialnetwork.repository.ChatMessageRepository;
import com.socialnetwork.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {
    
    @Autowired
    private ChatMessageRepository chatMessageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private NotificationService notificationService;
    
    public ChatMessage sendMessage(User sender, User receiver, String content) {
        ChatMessage message = new ChatMessage(sender, receiver, content);
        ChatMessage savedMessage = chatMessageRepository.save(message);
        
        // Enviar mensagem via WebSocket para o destinatário
        messagingTemplate.convertAndSendToUser(
            receiver.getEmail(),
            "/queue/messages",
            savedMessage
        );
        
        // Criar notificação
        notificationService.createNewMessageNotification(receiver, sender, content);
        
        return savedMessage;
    }
    
    public List<ChatMessage> getConversationHistory(Long user1Id, Long user2Id) {
        User user1 = userRepository.findById(user1Id).orElse(null);
        User user2 = userRepository.findById(user2Id).orElse(null);
        
        if (user1 != null && user2 != null) {
            return chatMessageRepository.findConversationBetweenUsers(user1, user2);
        }
        
        return List.of();
    }
    
    public List<ChatMessage> getConversation(Long user1Id, Long user2Id, User currentUser, User otherUser) {
        return getConversationHistory(user1Id, user2Id);
    }
    
    public List<User> getUsersInConversation(User user) {
        try {
            return chatMessageRepository.findUsersInConversationWith(user);
        } catch (Exception e) {
            System.err.println("Erro ao buscar usuários em conversação: " + e.getMessage());
            return List.of();
        }
    }
    
    public List<ChatMessage> getUnreadMessages(User user) {
        try {
            return chatMessageRepository.findUnreadMessages(user);
        } catch (Exception e) {
            System.err.println("Erro ao buscar mensagens não lidas: " + e.getMessage());
            return List.of();
        }
    }
    
    public Long getUnreadMessageCount(User user) {
        try {
            return chatMessageRepository.countUnreadMessages(user);
        } catch (Exception e) {
            System.err.println("Erro ao contar mensagens não lidas: " + e.getMessage());
            return 0L;
        }
    }
    
    public ChatMessage markAsRead(Long messageId, User user) {
        try {
            ChatMessage message = chatMessageRepository.findById(messageId).orElse(null);
            if (message != null && message.getReceiver().equals(user)) {
                // Atualizar status para READ se ainda não foi lida
                if (message.getStatus() != ChatMessage.MessageStatus.READ) {
                    message.setStatus(ChatMessage.MessageStatus.READ);
                    ChatMessage savedMessage = chatMessageRepository.save(message);
                    
                    // Notificar o remetente via WebSocket sobre a leitura
                    messagingTemplate.convertAndSendToUser(
                        message.getSender().getEmail(),
                        "/queue/message-status",
                        savedMessage
                    );
                    
                    return savedMessage;
                }
                return message;
            }
            return null;
        } catch (Exception e) {
            System.err.println("Erro ao marcar mensagem como lida: " + e.getMessage());
            return null;
        }
    }
}