package com.socialnetwork.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "friendships")
public class Friendship {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;
    
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "amigo_id", nullable = false)
    private User amigo;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAmizade status = StatusAmizade.PENDENTE;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum StatusAmizade {
        PENDENTE,
        ACEITA,
        REJEITADA,
        BLOQUEADA
    }
    
    public Friendship() {}
    
    public Friendship(User usuario, User amigo) {
        this.usuario = usuario;
        this.amigo = amigo;
        this.status = StatusAmizade.PENDENTE;
        this.createdAt = LocalDateTime.now();
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public User getUsuario() { return usuario; }
    public void setUsuario(User usuario) { this.usuario = usuario; }
    
    public User getAmigo() { return amigo; }
    public void setAmigo(User amigo) { this.amigo = amigo; }
    
    public StatusAmizade getStatus() { return status; }
    public void setStatus(StatusAmizade status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}