package com.socialnetwork.repository;

import com.socialnetwork.model.Post;
import com.socialnetwork.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    
    List<Post> findByAutorOrderByCreatedAtDesc(User autor);
    
    @Query("SELECT p FROM Post p WHERE p.autor.id IN :autorIds ORDER BY p.createdAt DESC")
    List<Post> findByAutorIdInOrderByCreatedAtDesc(@Param("autorIds") List<Long> autorIds);
    
    @Query("SELECT p FROM Post p WHERE p.autor = :autor OR p.autor.id IN " +
           "(SELECT f.amigo.id FROM Friendship f WHERE f.usuario = :autor AND f.status = 'ACEITA') OR " +
           "p.autor.id IN " +
           "(SELECT f.usuario.id FROM Friendship f WHERE f.amigo = :autor AND f.status = 'ACEITA') " +
           "ORDER BY p.createdAt DESC")
    List<Post> findPostsFromUserAndFriends(@Param("autor") User autor);
    
    @Query("SELECT COUNT(p) FROM Post p WHERE p.autor = :autor")
    Long countByAutor(@Param("autor") User autor);
}