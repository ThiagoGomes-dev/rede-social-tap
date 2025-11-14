package com.socialnetwork.controller;

import com.socialnetwork.dto.PostDTO;
import com.socialnetwork.dto.PostRequest;
import com.socialnetwork.model.Post;
import com.socialnetwork.model.User;
import com.socialnetwork.service.FileUploadService;
import com.socialnetwork.service.PostService;
import com.socialnetwork.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "*", maxAge = 3600)
public class PostController {
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private FileUploadService fileUploadService;
    
    @PostMapping
    public ResponseEntity<?> createPost(@RequestParam(value = "conteudo", required = false) String conteudo,
                                      @RequestParam(value = "imagem", required = false) MultipartFile imagem,
                                      Authentication authentication,
                                      @RequestHeader(value = "Content-Type", required = false) String contentType) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            
            if (conteudo == null || conteudo.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Conteúdo é obrigatório");
            }
            
            Post post = new Post(conteudo.trim(), currentUser);
            
            // Se tem imagem, faz upload
            if (imagem != null && !imagem.isEmpty()) {
                String imageUrl = fileUploadService.uploadImage(imagem);
                post.setFotoUrl(imageUrl);
            }
            
            Post savedPost = postService.createPost(post);
            return ResponseEntity.status(HttpStatus.CREATED).body(new PostDTO(savedPost));
        } catch (Exception e) {
            System.err.println("Erro ao criar post: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erro ao criar post: " + e.getMessage());
        }
    }
    
    @PostMapping("/json")
    public ResponseEntity<?> createPostJson(@Valid @RequestBody PostRequest postRequest, 
                                          Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            
            Post post = new Post(postRequest.getConteudo(), currentUser);
            Post savedPost = postService.createPost(post);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(new PostDTO(savedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao criar post: " + e.getMessage());
        }
    }
    
    @PostMapping("/with-image")
    public ResponseEntity<?> createPostWithImage(@RequestParam("conteudo") String conteudo,
                                               @RequestParam(value = "foto", required = false) MultipartFile foto,
                                               Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            
            Post post = new Post(conteudo, currentUser);
            
            if (foto != null && !foto.isEmpty()) {
                String fotoUrl = fileUploadService.uploadImage(foto);
                post.setFotoUrl(fotoUrl);
            }
            
            Post savedPost = postService.createPost(post);
            return ResponseEntity.status(HttpStatus.CREATED).body(new PostDTO(savedPost));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao criar post: " + e.getMessage());
        }
    }
    
    @GetMapping("/feed")
    public ResponseEntity<?> getFeed(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<Post> posts = postService.getFeedPosts(currentUser);
            
            List<PostDTO> postDTOs = posts.stream()
                .map(PostDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(postDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao carregar feed: " + e.getMessage());
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getPostsByUser(@PathVariable Long userId) {
        try {
            Optional<User> user = userService.findById(userId);
            if (user.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            List<Post> posts = postService.getPostsByAutor(user.get());
            List<PostDTO> postDTOs = posts.stream()
                .map(PostDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(postDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao carregar posts: " + e.getMessage());
        }
    }
    
    @GetMapping("/my-posts")
    public ResponseEntity<?> getMyPosts(Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            List<Post> posts = postService.getPostsByAutor(currentUser);
            
            List<PostDTO> postDTOs = posts.stream()
                .map(PostDTO::new)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(postDTOs);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao carregar posts: " + e.getMessage());
        }
    }
    
    @PostMapping("/{id}/like")
    public ResponseEntity<?> likePost(@PathVariable Long id, Authentication authentication) {
        try {
            Optional<Post> post = postService.findById(id);
            
            if (post.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            // Por simplicidade, vamos apenas retornar dados mockados
            // TODO: Implementar lógica real de curtidas
            return ResponseEntity.ok().body(new java.util.HashMap<String, Object>() {{
                put("curtidas", 1);
                put("jaFezCurtida", true);
            }});
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao curtir post: " + e.getMessage());
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePost(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = (User) authentication.getPrincipal();
            Optional<Post> post = postService.findById(id);
            
            if (post.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            if (!post.get().getAutor().getId().equals(currentUser.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Você não tem permissão para excluir este post");
            }
            
            postService.deletePost(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erro ao excluir post: " + e.getMessage());
        }
    }
}