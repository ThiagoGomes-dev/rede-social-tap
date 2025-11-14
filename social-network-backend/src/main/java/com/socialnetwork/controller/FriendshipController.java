package com.socialnetwork.controller;

import com.socialnetwork.dto.MessageResponse;
import com.socialnetwork.model.Friendship;
import com.socialnetwork.model.User;
import com.socialnetwork.service.FriendshipService;
import com.socialnetwork.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/friendship")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FriendshipController {
    
    @Autowired
    private FriendshipService friendshipService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/send/{userId}")
    public ResponseEntity<?> sendFriendRequest(@PathVariable Long userId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Optional<User> targetUser = userService.findById(userId);
            
            if (targetUser.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            friendshipService.sendFriendRequest(currentUser, targetUser.get());
            return ResponseEntity.ok(new MessageResponse("Solicitação de amizade enviada com sucesso"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erro ao enviar solicitação: " + e.getMessage()));
        }
    }
    
    @PostMapping("/accept/{friendshipId}")
    public ResponseEntity<?> acceptFriendRequest(@PathVariable Long friendshipId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Friendship friendship = friendshipService.acceptFriendRequest(friendshipId);
            
            // Verificar se o usuário atual é o destinatário da solicitação
            if (!friendship.getAmigo().getId().equals(currentUser.getId())) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Você não pode aceitar esta solicitação"));
            }
            
            return ResponseEntity.ok(new MessageResponse("Solicitação de amizade aceita"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erro ao aceitar solicitação: " + e.getMessage()));
        }
    }
    
    @PostMapping("/reject/{friendshipId}")
    public ResponseEntity<?> rejectFriendRequest(@PathVariable Long friendshipId, Authentication authentication) {
        try {
            friendshipService.rejectFriendRequest(friendshipId);
            
            return ResponseEntity.ok(new MessageResponse("Solicitação de amizade rejeitada"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erro ao rejeitar solicitação: " + e.getMessage()));
        }
    }
    
    @GetMapping("/pending")
    public ResponseEntity<?> getPendingRequests(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<Friendship> pendingRequests = friendshipService.getPendingFriendRequests(currentUser);
            
            // Mapear para o formato esperado pelo frontend
            List<java.util.Map<String, Object>> mappedRequests = pendingRequests.stream()
                .map(friendship -> {
                    java.util.Map<String, Object> request = new java.util.HashMap<>();
                    request.put("id", friendship.getId());
                    request.put("sender", friendship.getUsuario()); // O usuário que enviou
                    request.put("criadoEm", friendship.getCreatedAt());
                    return request;
                })
                .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(mappedRequests);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erro ao carregar solicitações: " + e.getMessage()));
        }
    }
    
    @DeleteMapping("/remove/{userId}")
    public ResponseEntity<?> removeFriend(@PathVariable Long userId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Optional<User> friend = userService.findById(userId);
            
            if (friend.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            friendshipService.removeFriendship(currentUser, friend.get());
            return ResponseEntity.ok(new MessageResponse("Amizade removida com sucesso"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erro ao remover amizade: " + e.getMessage()));
        }
    }
    
    @GetMapping("/status/{userId}")
    public ResponseEntity<?> getFriendshipStatus(@PathVariable Long userId, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Optional<User> otherUser = userService.findById(userId);
            
            if (otherUser.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Optional<Friendship> friendship = friendshipService.findFriendshipBetweenUsers(currentUser, otherUser.get());
            
            if (friendship.isEmpty()) {
                return ResponseEntity.ok(new FriendshipStatusResponse("NONE", null));
            }
            
            Friendship f = friendship.get();
            String status = f.getStatus().toString();
            boolean isRequester = f.getUsuario().getId().equals(currentUser.getId());
            
            return ResponseEntity.ok(new FriendshipStatusResponse(status, f.getId(), isRequester));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Erro ao verificar status: " + e.getMessage()));
        }
    }
    
    public static class FriendshipStatusResponse {
        private String status;
        private Long friendshipId;
        private boolean isRequester;
        
        public FriendshipStatusResponse(String status, Long friendshipId) {
            this.status = status;
            this.friendshipId = friendshipId;
        }
        
        public FriendshipStatusResponse(String status, Long friendshipId, boolean isRequester) {
            this.status = status;
            this.friendshipId = friendshipId;
            this.isRequester = isRequester;
        }
        
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        
        public Long getFriendshipId() { return friendshipId; }
        public void setFriendshipId(Long friendshipId) { this.friendshipId = friendshipId; }
        
        public boolean isRequester() { return isRequester; }
        public void setRequester(boolean requester) { isRequester = requester; }
    }
}