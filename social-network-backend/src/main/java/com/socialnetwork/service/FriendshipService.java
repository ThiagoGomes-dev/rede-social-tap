package com.socialnetwork.service;

import com.socialnetwork.model.Friendship;
import com.socialnetwork.model.Friendship.StatusAmizade;
import com.socialnetwork.model.User;
import com.socialnetwork.repository.FriendshipRepository;
import com.socialnetwork.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class FriendshipService {
    
    @Autowired
    private FriendshipRepository friendshipRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public Friendship sendFriendRequest(User usuario, User amigo) {
        // Verificar se já existe amizade entre os usuários
        Optional<Friendship> existingFriendship = friendshipRepository.findFriendshipBetweenUsers(usuario, amigo);
        
        if (existingFriendship.isPresent()) {
            throw new RuntimeException("Já existe uma solicitação de amizade entre estes usuários");
        }
        
        if (usuario.getId().equals(amigo.getId())) {
            throw new RuntimeException("Não é possível enviar solicitação de amizade para si mesmo");
        }
        
        Friendship friendship = new Friendship(usuario, amigo);
        Friendship savedFriendship = friendshipRepository.save(friendship);
        
        // Criar notificação para o destinatário
        notificationService.createFriendRequestNotification(amigo, usuario);
        
        return savedFriendship;
    }
    
    public Friendship acceptFriendRequest(Long friendshipId) {
        Optional<Friendship> friendship = friendshipRepository.findById(friendshipId);
        
        if (friendship.isEmpty()) {
            throw new RuntimeException("Solicitação de amizade não encontrada");
        }
        
        Friendship f = friendship.get();
        f.setStatus(StatusAmizade.ACEITA);
        Friendship savedFriendship = friendshipRepository.save(f);
        
        // Criar notificação para quem enviou a solicitação
        notificationService.createFriendAcceptedNotification(f.getUsuario(), f.getAmigo());
        
        return savedFriendship;
    }
    
    public void rejectFriendRequest(Long friendshipId) {
        Optional<Friendship> friendship = friendshipRepository.findById(friendshipId);
        
        if (friendship.isEmpty()) {
            throw new RuntimeException("Solicitação de amizade não encontrada");
        }
        
        Friendship f = friendship.get();
        f.setStatus(StatusAmizade.REJEITADA);
        friendshipRepository.save(f);
    }
    
    @Cacheable(value = "userFriends", key = "#user.id", cacheManager = "redisCacheManager")
    public List<User> getUserFriends(User user) {
        return List.of(); // Simplificado por agora
    }
    
    public List<User> getFriends(Long userId) {
        try {
            User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
            
            System.out.println("=== DEBUG getFriends ===");
            System.out.println("User ID: " + user.getId());
            System.out.println("User Nome: " + user.getNome());
            
            // Buscar todas as amizades aceitas onde o usuário está envolvido
            List<Friendship> friendships = friendshipRepository.findAcceptedFriendshipsByUser(user);
            System.out.println("Amizades encontradas: " + friendships.size());
            
            // Extrair os amigos da relação bidirecional
            List<User> friends = new ArrayList<>();
            for (Friendship friendship : friendships) {
                if (friendship.getUsuario().getId().equals(userId)) {
                    friends.add(friendship.getAmigo());
                } else {
                    friends.add(friendship.getUsuario());
                }
            }
            
            System.out.println("Amigos processados: " + friends.size());
            
            return friends;
        } catch (Exception e) {
            System.out.println("Erro ao buscar amigos: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    public List<Friendship> getPendingFriendRequests(User user) {
        return friendshipRepository.findPendingFriendshipRequests(user);
    }
    
    public Long countFriends(User user) {
        return friendshipRepository.countFriendsByUser(user);
    }
    
    public Optional<Friendship> findFriendshipBetweenUsers(User user1, User user2) {
        return friendshipRepository.findFriendshipBetweenUsers(user1, user2);
    }
    
    public void removeFriendship(User user1, User user2) {
        Optional<Friendship> friendship = friendshipRepository.findFriendshipBetweenUsers(user1, user2);
        if (friendship.isPresent()) {
            friendshipRepository.delete(friendship.get());
        }
    }
}