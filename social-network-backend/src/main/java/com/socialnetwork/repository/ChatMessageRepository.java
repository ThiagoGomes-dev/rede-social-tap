package com.socialnetwork.repository;

import com.socialnetwork.model.ChatMessage;
import com.socialnetwork.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    @Query("SELECT c FROM ChatMessage c WHERE " +
           "(c.sender = :user1 AND c.receiver = :user2) OR " +
           "(c.sender = :user2 AND c.receiver = :user1) " +
           "ORDER BY c.createdAt ASC")
    List<ChatMessage> findConversationBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    @Query("SELECT c FROM ChatMessage c WHERE " +
           "c.receiver = :user AND c.status != 'READ' " +
           "ORDER BY c.createdAt DESC")
    List<ChatMessage> findUnreadMessages(@Param("user") User user);
    
    @Query("SELECT DISTINCT u FROM User u WHERE u.id IN (" +
           "SELECT CASE WHEN c.sender.id = :#{#currentUser.id} THEN c.receiver.id ELSE c.sender.id END " +
           "FROM ChatMessage c WHERE c.sender = :currentUser OR c.receiver = :currentUser)")
    List<User> findUsersInConversationWith(@Param("currentUser") User currentUser);
    
    @Query("SELECT c FROM ChatMessage c WHERE " +
           "(c.sender = :user1 AND c.receiver = :user2) OR " +
           "(c.sender = :user2 AND c.receiver = :user1) " +
           "ORDER BY c.createdAt DESC LIMIT 1")
    ChatMessage findLastMessageBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    @Query("SELECT COUNT(c) FROM ChatMessage c WHERE " +
           "c.receiver = :user AND c.status != 'READ'")
    Long countUnreadMessages(@Param("user") User user);
}