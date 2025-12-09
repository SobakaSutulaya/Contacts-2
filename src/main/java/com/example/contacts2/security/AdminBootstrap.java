package com.example.contacts2.security;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {

    @Bean
    CommandLineRunner createAdmin(UserAccountRepository repo,
                                  PasswordEncoder encoder) {
        return args -> {
            // Если admin ещё не существует — создаём
            if (!repo.findByUsername("admin").isPresent()) {
                UserAccount admin = new UserAccount();
                admin.setUsername("admin");
                admin.setPassword(encoder.encode("admin123")); // поменяй потом
                admin.setRole(Role.ADMIN);
                repo.save(admin);
            }
        };
    }
}
