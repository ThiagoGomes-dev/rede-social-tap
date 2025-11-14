package com.socialnetwork.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Component
public class WebSocketEventListener {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    // Map para armazenar usuários conectados
    private Map<String, String> connectedUsers = new ConcurrentHashMap<>();
    
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) headerAccessor.getSessionAttributes().get("username");
        
        if (username != null) {
            connectedUsers.put(headerAccessor.getSessionId(), username);
            
            // Notificar outros usuários que alguém se conectou
            messagingTemplate.convertAndSend("/topic/user-status", 
                Map.of(
                    "username", username,
                    "status", "online",
                    "type", "USER_CONNECTED"
                )
            );
            
            System.out.println("Usuário conectado: " + username);
        }
    }
    
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String sessionId = headerAccessor.getSessionId();
        String username = connectedUsers.remove(sessionId);
        
        if (username != null) {
            // Notificar outros usuários que alguém se desconectou
            messagingTemplate.convertAndSend("/topic/user-status",
                Map.of(
                    "username", username,
                    "status", "offline",
                    "type", "USER_DISCONNECTED"
                )
            );
            
            System.out.println("Usuário desconectado: " + username);
        }
    }
    
    public Map<String, String> getConnectedUsers() {
        return new ConcurrentHashMap<>(connectedUsers);
    }
    
    public boolean isUserConnected(String username) {
        return connectedUsers.containsValue(username);
    }
}