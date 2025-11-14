package com.socialnetwork.dto;

import com.socialnetwork.model.User;

import java.time.LocalDateTime;

public class UserDTO {
    
    private Long id;
    private String nome;
    private String username;
    private String email;
    private String mensagem;
    private String fotoPerfil;
    private LocalDateTime createdAt;
    private Long totalPosts;
    private Long totalAmigos;
    
    public UserDTO() {}
    
    public UserDTO(User user) {
        this.id = user.getId();
        this.nome = user.getNome();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.mensagem = user.getMensagem();
        this.fotoPerfil = user.getFotoPerfil();
        this.createdAt = user.getCreatedAt();
    }
    
    public UserDTO(User user, Long totalPosts, Long totalAmigos) {
        this(user);
        this.totalPosts = totalPosts;
        this.totalAmigos = totalAmigos;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }
    
    public String getFotoPerfil() { return fotoPerfil; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public Long getTotalPosts() { return totalPosts; }
    public void setTotalPosts(Long totalPosts) { this.totalPosts = totalPosts; }
    
    public Long getTotalAmigos() { return totalAmigos; }
    public void setTotalAmigos(Long totalAmigos) { this.totalAmigos = totalAmigos; }
}