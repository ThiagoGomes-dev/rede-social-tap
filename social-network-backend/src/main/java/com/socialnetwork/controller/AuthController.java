package com.socialnetwork.controller;

import com.socialnetwork.config.JwtUtil;
import com.socialnetwork.dto.*;
import com.socialnetwork.model.User;
import com.socialnetwork.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            // Verificar se username já existe
            if (userService.existsByUsername(registerRequest.getUsername())) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Erro: Username já está em uso!"));
            }
            
            // Verificar se email já existe
            if (userService.existsByEmail(registerRequest.getEmail())) {
                return ResponseEntity.badRequest()
                    .body(new MessageResponse("Erro: Email já está em uso!"));
            }
            
            // Criar novo usuário
            User user = new User(
                registerRequest.getNome(),
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                registerRequest.getPassword(),
                registerRequest.getMensagem()
            );
            
            User savedUser = userService.createUser(user);
            String token = jwtUtil.generateToken(savedUser.getUsername());
            
            return ResponseEntity.ok(new AuthResponse(token, savedUser));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageResponse("Erro interno do servidor: " + e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Determinar se é email ou username
            String identifier = loginRequest.getUsername();
            String usernameForAuth = identifier;
            
            // Se parece com email, buscar o username correspondente
            if (identifier.contains("@")) {
                User user = userService.findByEmail(identifier);
                if (user != null) {
                    usernameForAuth = user.getUsername();
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new MessageResponse("Credenciais inválidas!"));
                }
            }
            
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    usernameForAuth,
                    loginRequest.getPassword()
                )
            );
            
            User user = (User) authentication.getPrincipal();
            String token = jwtUtil.generateToken(user.getUsername());
            
            return ResponseEntity.ok(new AuthResponse(token, user));
            
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Credenciais inválidas!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageResponse("Erro interno do servidor: " + e.getMessage()));
        }
    }
    
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtUtil.validateToken(token) && !jwtUtil.isTokenExpired(token)) {
                    String username = jwtUtil.getUsernameFromToken(token);
                    User user = userService.findByUsername(username).orElse(null);
                    if (user != null) {
                        return ResponseEntity.ok(new UserDTO(user));
                    }
                }
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Token inválido ou expirado"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new MessageResponse("Token inválido"));
        }
    }
}