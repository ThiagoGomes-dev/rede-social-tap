package com.socialnetwork;

import com.socialnetwork.model.User;
import com.socialnetwork.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;

@SpringBootApplication
@EnableCaching
public class SocialNetworkBackendApplication {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(SocialNetworkBackendApplication.class, args);
    }
    
    @PostConstruct
    public void init() {
        // Criar usuário admin padrão se não existir
        if (!userRepository.existsByEmail("admin@social.com")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@social.com");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNome("Administrador");
            admin.setMensagem("Usuário administrador do sistema");
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
            System.out.println("✓ Usuário admin criado!");
            System.out.println("  Email: admin@social.com");
            System.out.println("  Senha: 123456");
        }
        
        // Criar alguns usuários de teste
        createTestUsers();
    }
    
    private void createTestUsers() {
        String[] testUsers = {
            "joao@teste.com|joao123|João Silva|Desenvolvedor Java",
            "maria@teste.com|maria123|Maria Santos|Designer UI/UX", 
            "pedro@teste.com|pedro123|Pedro Costa|Analista de Sistemas"
        };
        
        for (String userData : testUsers) {
            String[] parts = userData.split("\\|");
            String email = parts[0];
            String password = parts[1];
            String nome = parts[2];
            String mensagem = parts[3];
            
            if (!userRepository.existsByEmail(email)) {
                User user = new User();
                user.setUsername(email.split("@")[0]);
                user.setEmail(email);
                user.setPassword(passwordEncoder.encode(password));
                user.setNome(nome);
                user.setMensagem(mensagem);
                user.setCreatedAt(LocalDateTime.now());
                userRepository.save(user);
                System.out.println("✓ Usuário teste criado: " + email + " (senha: " + password + ")");
            }
        }
    }

}