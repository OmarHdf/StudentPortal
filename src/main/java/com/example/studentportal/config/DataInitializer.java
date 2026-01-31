package com.example.studentportal.config;

import com.example.studentportal.model.User;
import com.example.studentportal.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdmin(UserRepository userRepository,
                                PasswordEncoder passwordEncoder) {

        return args -> {

            // Vérifie si l'admin existe déjà
            if (userRepository.findByUsername("admin") == null) {

                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@studentportal.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole("ADMIN"); // ⚠ PAS ROLE_ADMIN

                userRepository.save(admin);

                System.out.println("✅ Compte ADMIN créé avec succès");
            } else {
                System.out.println("ℹ️ Compte ADMIN existe déjà");
            }
        };
    }
}
