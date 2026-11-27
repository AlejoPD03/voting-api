package com.votaciones.api.config;

import com.votaciones.api.model.User;
import com.votaciones.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        String adminEmail = "admin@votaciones.com";
        if (!userRepository.existsByEmail(adminEmail)) {
            User admin = new User(
                    "Administrador General",
                    adminEmail,
                    passwordEncoder.encode("admin123"),
                    "ADMIN",
                    null);
            userRepository.save(admin);
        }
    }
}