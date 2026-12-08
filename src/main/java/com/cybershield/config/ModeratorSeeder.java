
package com.cybershield.config;

import com.cybershield.domain.Role;
import com.cybershield.domain.User;
import com.cybershield.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class ModeratorSeeder {

    @Bean
    CommandLineRunner createModerator(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.moderator.email:}") String email,
            @Value("${app.moderator.password:}") String password) {

        return args -> {

            if (email.isBlank() || password.isBlank()) {
                System.out.println(
                        "Moderator not created: configure moderator credentials."
                );
                return;
            }

            if (password.length() < 12) {
                throw new IllegalStateException(
                        "Moderator password must be at least 12 characters."
                );
            }

            String normalizedEmail = email.trim().toLowerCase();

            if (userRepository.existsByEmail(normalizedEmail)) {
                return;
            }

            User moderator = new User();
            moderator.setFullName("CyberShield Moderator");
            moderator.setEmail(normalizedEmail);
            moderator.setPassword(passwordEncoder.encode(password));
            moderator.setRole(Role.MODERATOR);
            moderator.setEnabled(true);

            userRepository.save(moderator);

            System.out.println("Initial moderator account created.");
        };
    }
}
