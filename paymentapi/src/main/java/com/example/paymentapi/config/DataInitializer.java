package com.example.paymentapi.config;

import com.example.paymentapi.entity.User;
import com.example.paymentapi.repository.UserRepository;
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
    public void run(String... args) throws Exception {
        // Создаем тестового пользователя если его нет
        if (userRepository.findByUsername("testuser").isEmpty()) {
            User user = new User("testuser", passwordEncoder.encode("password123"));
            userRepository.save(user);
            System.out.println("Created test user: testuser / password123");
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            User user = new User("admin", passwordEncoder.encode("admin123"));
            userRepository.save(user);
            System.out.println("Created admin user: admin / admin123");
        }
    }
}