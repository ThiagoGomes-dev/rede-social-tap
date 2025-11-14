package com.socialnetwork.service;

import com.socialnetwork.model.Post;
import com.socialnetwork.model.User;
import com.socialnetwork.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    public Post createPost(Post post) {
        return postRepository.save(post);
    }
    
    @Cacheable(value = "userPosts", key = "#autor.id", cacheManager = "redisCacheManager")
    public List<Post> getPostsByAutor(User autor) {
        return postRepository.findByAutorOrderByCreatedAtDesc(autor);
    }
    
    // Removendo cache temporariamente para debug
    public List<Post> getFeedPosts(User user) {
        System.out.println("=== DEBUG FEED POSTS ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Nome: " + user.getNome());
        
        List<Post> feedPosts = postRepository.findPostsFromUserAndFriends(user);
        System.out.println("Feed posts encontrados: " + feedPosts.size());
        
        if (feedPosts.isEmpty()) {
            // Se não encontrar posts do feed, vamos buscar apenas os posts do usuário
            List<Post> userPosts = postRepository.findByAutorOrderByCreatedAtDesc(user);
            System.out.println("Posts do usuário encontrados: " + userPosts.size());
            return userPosts;
        }
        
        return feedPosts;
    }
    
    public Optional<Post> findById(Long id) {
        return postRepository.findById(id);
    }
    
    public Post updatePost(Post post) {
        return postRepository.save(post);
    }
    
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }
    
    public Long countPostsByAutor(User autor) {
        return postRepository.countByAutor(autor);
    }
    
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }
}