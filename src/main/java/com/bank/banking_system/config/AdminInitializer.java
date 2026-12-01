
package com.bank.banking_system.config;

import com.bank.banking_system.entity.User;
import com.bank.banking_system.repository.UserRepository;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    public ApplicationRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String username = System.getenv("BANK_ADMIN_USERNAME");
            String password = System.getenv("BANK_ADMIN_PASSWORD");

            if (username == null || username.isBlank()
                    || password == null || password.isBlank()) {
                System.out.println("Admin setup skipped: environment variables not configured.");
                return;
            }

            if (!userRepository.existsByUsername(username)) {

                User admin = new User();

                admin.setUsername(username);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(User.Role.ADMIN);
                admin.setIsActive(true);

                userRepository.save(admin);

                System.out.println("Initial admin account created successfully.");
            } else {
                System.out.println("Admin account already exists.");
            }
        };
    }
}
