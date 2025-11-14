package com.socialnetwork.controller;

import com.socialnetwork.dto.MessageResponse;
import com.socialnetwork.model.Notification;
import com.socialnetwork.model.User;
import com.socialnetwork.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "*", maxAge = 3600)
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping
    public ResponseEntity<?> getUserNotifications(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<Notification> notifications = notificationService.getUserNotifications(currentUser);
            return ResponseEntity.ok(notifications);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao buscar notificações: " + e.getMessage()));
        }
    }
    
    @GetMapping("/unread")
    public ResponseEntity<?> getUnreadNotifications(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<Notification> notifications = notificationService.getUnreadNotifications(currentUser);
            return ResponseEntity.ok(notifications);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao buscar notificações não lidas: " + e.getMessage()));
        }
    }
    
    @GetMapping("/unread/count")
    public ResponseEntity<?> getUnreadNotificationCount(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long count = notificationService.getUnreadNotificationCount(currentUser);
            return ResponseEntity.ok(Map.of("count", count));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao contar notificações não lidas: " + e.getMessage()));
        }
    }
    
    @PutMapping("/{notificationId}/mark-read")
    public ResponseEntity<?> markAsRead(@PathVariable Long notificationId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Notification notification = notificationService.markAsRead(notificationId, currentUser);
            
            if (notification == null) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Notificação não encontrada ou não pertence ao usuário"));
            }
            
            return ResponseEntity.ok(notification);
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao marcar notificação como lida: " + e.getMessage()));
        }
    }
    
    @PutMapping("/mark-all-read")
    public ResponseEntity<?> markAllAsRead(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            notificationService.markAllAsRead(currentUser);
            return ResponseEntity.ok(new MessageResponse("Todas as notificações foram marcadas como lidas"));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new MessageResponse("Erro ao marcar notificações como lidas: " + e.getMessage()));
        }
    }
}