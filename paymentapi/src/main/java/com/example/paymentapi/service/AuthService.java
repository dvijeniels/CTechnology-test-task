package com.example.paymentapi.service;

import com.example.paymentapi.entity.LoginAttempt;
import com.example.paymentapi.entity.User;
import com.example.paymentapi.repository.LoginAttemptRepository;
import com.example.paymentapi.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class AuthService {

    private final UserRepository userRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Лимиты для защиты от брутфорса
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_TIME_MINUTES = 15;

    public AuthService(UserRepository userRepository,
            LoginAttemptRepository loginAttemptRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.loginAttemptRepository = loginAttemptRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public Optional<String> authenticate(String username, String password, String ipAddress) {
        // Проверяем лимит попыток
        if (isBlocked(ipAddress)) {
            return Optional.empty();
        }

        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent() && passwordEncoder.matches(password, userOpt.get().getPassword())) {
            // Успешная авторизация
            loginAttemptRepository.save(new LoginAttempt(ipAddress, username, true));
            String token = jwtService.generateToken(username);
            return Optional.of(token);
        } else {
            // Неудачная попытка
            loginAttemptRepository.save(new LoginAttempt(ipAddress, username, false));
            return Optional.empty();
        }
    }

    private boolean isBlocked(String ipAddress) {
        LocalDateTime since = LocalDateTime.now().minusMinutes(LOCK_TIME_MINUTES);
        int failedAttempts = loginAttemptRepository.countFailedAttemptsSince(ipAddress, since);
        return failedAttempts >= MAX_FAILED_ATTEMPTS;
    }

    public User registerUser(String username, String password) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("User already exists");
        }

        User user = new User(username, passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    public void cleanupOldAttempts() {
        LocalDateTime expiryTime = LocalDateTime.now().minusHours(24);
        loginAttemptRepository.deleteOldAttempts(expiryTime);
    }
}