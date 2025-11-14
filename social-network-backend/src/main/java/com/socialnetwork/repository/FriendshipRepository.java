package com.socialnetwork.repository;

import com.socialnetwork.model.Friendship;
import com.socialnetwork.model.Friendship.StatusAmizade;
import com.socialnetwork.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {
    
    @Query("SELECT f FROM Friendship f WHERE " +
           "(f.usuario = :user1 AND f.amigo = :user2) OR " +
           "(f.usuario = :user2 AND f.amigo = :user1)")
    Optional<Friendship> findFriendshipBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    @Query("SELECT f FROM Friendship f WHERE " +
           "f.usuario = :user AND f.status = :status")
    List<Friendship> findByUsuarioAndStatus(@Param("user") User user, @Param("status") StatusAmizade status);
    
    @Query("SELECT f FROM Friendship f WHERE " +
           "f.amigo = :user AND f.status = :status")
    List<Friendship> findByAmigoAndStatus(@Param("user") User user, @Param("status") StatusAmizade status);
    
    @Query("SELECT f FROM Friendship f WHERE " +
           "(f.usuario = :user OR f.amigo = :user) AND f.status = 'ACEITA'")
    List<Friendship> findAcceptedFriendshipsByUser(@Param("user") User user);
    
    // Removida consulta JPQL problemática - usando método manual no service
    
    @Query("SELECT COUNT(f) FROM Friendship f WHERE " +
           "(f.usuario = :user OR f.amigo = :user) AND f.status = 'ACEITA'")
    Long countFriendsByUser(@Param("user") User user);
    
    @Query("SELECT f FROM Friendship f WHERE f.amigo = :user AND f.status = 'PENDENTE'")
    List<Friendship> findPendingFriendshipRequests(@Param("user") User user);
}