package com.socialnetwork.dto;

import com.socialnetwork.model.Post;

import java.time.LocalDateTime;

public class PostDTO {
    
    private Long id;
    private String conteudo;
    private String fotoUrl;
    private LocalDateTime createdAt;
    private UserDTO autor;
    
    public PostDTO() {}
    
    public PostDTO(Post post) {
        this.id = post.getId();
        this.conteudo = post.getConteudo();
        this.fotoUrl = post.getFotoUrl();
        this.createdAt = post.getCreatedAt();
        this.autor = new UserDTO(post.getAutor());
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getConteudo() { return conteudo; }
    public void setConteudo(String conteudo) { this.conteudo = conteudo; }
    
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public UserDTO getAutor() { return autor; }
    public void setAutor(UserDTO autor) { this.autor = autor; }
}