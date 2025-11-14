package com.socialnetwork.service;

import com.socialnetwork.model.Notification;
import com.socialnetwork.model.User;
import com.socialnetwork.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Cacheable(value = "userNotifications", key = "#user.id")
    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    @Cacheable(value = "unreadNotifications", key = "#user.id")
    public List<Notification> getUnreadNotifications(User user) {
        return notificationRepository.findByUserAndReadFalseOrderByCreatedAtDesc(user);
    }
    
    public Long getUnreadNotificationCount(User user) {
        return notificationRepository.countUnreadNotifications(user);
    }
    
    public Notification createNotification(User user, String title, String message, Notification.NotificationType type) {
        Notification notification = new Notification(user, title, message, type);
        Notification savedNotification = notificationRepository.save(notification);
        
        // Enviar notificação em tempo real via WebSocket
        messagingTemplate.convertAndSendToUser(
            user.getUsername(),
            "/queue/notifications",
            savedNotification
        );
        
        // Limpar cache
        evictUserNotificationsCache(user.getId());
        
        return savedNotification;
    }
    
    public Notification createNotification(User user, User fromUser, String title, String message, 
                                         Notification.NotificationType type, Long relatedId) {
        Notification notification = new Notification(user, fromUser, title, message, type, relatedId);
        Notification savedNotification = notificationRepository.save(notification);
        
        // Enviar notificação em tempo real via WebSocket
        messagingTemplate.convertAndSendToUser(
            user.getUsername(),
            "/queue/notifications",
            savedNotification
        );
        
        // Limpar cache
        evictUserNotificationsCache(user.getId());
        
        return savedNotification;
    }
    
    public void createFriendRequestNotification(User receiver, User sender) {
        createNotification(
            receiver, 
            sender, 
            "Nova solicitação de amizade", 
            sender.getNome() + " quer ser seu amigo",
            Notification.NotificationType.FRIEND_REQUEST,
            sender.getId()
        );
    }
    
    public void createFriendAcceptedNotification(User receiver, User sender) {
        createNotification(
            receiver, 
            sender, 
            "Solicitação de amizade aceita", 
            sender.getNome() + " aceitou sua solicitação de amizade",
            Notification.NotificationType.FRIEND_ACCEPTED,
            sender.getId()
        );
    }
    
    public void createNewPostNotification(User receiver, User sender, String postContent) {
        createNotification(
            receiver, 
            sender, 
            "Nova postagem de " + sender.getNome(), 
            postContent.length() > 50 ? postContent.substring(0, 50) + "..." : postContent,
            Notification.NotificationType.NEW_POST,
            null
        );
    }
    
    public void createNewMessageNotification(User receiver, User sender, String messageContent) {
        createNotification(
            receiver, 
            sender, 
            "Nova mensagem de " + sender.getNome(), 
            messageContent.length() > 50 ? messageContent.substring(0, 50) + "..." : messageContent,
            Notification.NotificationType.NEW_MESSAGE,
            sender.getId()
        );
    }
    
    public Notification markAsRead(Long notificationId, User user) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification != null && notification.getUser().equals(user)) {
            notification.setRead(true);
            Notification savedNotification = notificationRepository.save(notification);
            
            // Limpar cache
            evictUserNotificationsCache(user.getId());
            
            return savedNotification;
        }
        return null;
    }
    
    public void markAllAsRead(User user) {
        notificationRepository.markAllAsReadForUser(user);
        
        // Limpar cache
        evictUserNotificationsCache(user.getId());
    }
    
    @CacheEvict(value = {"userNotifications", "unreadNotifications"}, key = "#userId")
    public void evictUserNotificationsCache(Long userId) {
        // Cache será limpo automaticamente
    }
}