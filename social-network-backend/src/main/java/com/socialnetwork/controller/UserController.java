package com.socialnetwork.controller;

import com.socialnetwork.dto.UserDTO;
import com.socialnetwork.model.User;
import com.socialnetwork.service.FriendshipService;
import com.socialnetwork.service.PostService;
import com.socialnetwork.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private FriendshipService friendshipService;
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Long totalPosts = postService.countPostsByAutor(currentUser);
            Long totalAmigos = friendshipService.countFriends(currentUser);
            
            UserDTO userDTO = new UserDTO(currentUser, totalPosts, totalAmigos);
            return ResponseEntity.ok(userDTO);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao buscar usuário atual: " + e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable Long id) {
        try {
            Optional<User> user = userService.findById(id);
            if (user.isPresent()) {
                Long totalPosts = postService.countPostsByAutor(user.get());
                Long totalAmigos = friendshipService.countFriends(user.get());
                
                UserDTO userDTO = new UserDTO(user.get(), totalPosts, totalAmigos);
                return ResponseEntity.ok(userDTO);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao buscar usuário: " + e.getMessage());
        }
    }
    
    @GetMapping("/username/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        try {
            Optional<User> user = userService.findByUsername(username);
            if (user.isPresent()) {
                Long totalPosts = postService.countPostsByAutor(user.get());
                Long totalAmigos = friendshipService.countFriends(user.get());
                
                UserDTO userDTO = new UserDTO(user.get(), totalPosts, totalAmigos);
                return ResponseEntity.ok(userDTO);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao buscar usuário: " + e.getMessage());
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<?> searchUsers(@RequestParam String q, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<User> users = userService.searchUsers(q, currentUser.getId());
            
            List<UserDTO> userDTOs = users.stream()
                .map(user -> {
                    Long totalPosts = postService.countPostsByAutor(user);
                    Long totalAmigos = friendshipService.countFriends(user);
                    return new UserDTO(user, totalPosts, totalAmigos);
                })
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(userDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro na busca: " + e.getMessage());
        }
    }
    
    @GetMapping("/friends")
    public ResponseEntity<?> getFriends(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            System.out.println("=== DEBUG FRIENDS ===");
            System.out.println("Current User ID: " + currentUser.getId());
            System.out.println("Current User Nome: " + currentUser.getNome());
            
            List<User> friends = friendshipService.getFriends(currentUser.getId());
            System.out.println("Friends count: " + friends.size());
            for (User friend : friends) {
                System.out.println("Friend: " + friend.getId() + " - " + friend.getNome());
            }
            
            List<UserDTO> friendDTOs = friends.stream()
                .map(friend -> {
                    Long totalPosts = postService.countPostsByAutor(friend);
                    Long totalAmigos = friendshipService.countFriends(friend);
                    return new UserDTO(friend, totalPosts, totalAmigos);
                })
                .collect(Collectors.toList());
            
            System.out.println("Friend DTOs count: " + friendDTOs.size());
            return ResponseEntity.ok(friendDTOs);
        } catch (Exception e) {
            System.out.println("Erro ao buscar amigos: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erro ao buscar amigos: " + e.getMessage());
        }
    }
}