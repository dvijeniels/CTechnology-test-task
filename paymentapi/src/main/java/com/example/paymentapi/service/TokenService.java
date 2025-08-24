package com.example.paymentapi.service;

import com.example.paymentapi.entity.InvalidatedToken;
import com.example.paymentapi.repository.InvalidatedTokenRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

@Service
@Transactional
public class TokenService {

    private final InvalidatedTokenRepository invalidatedTokenRepository;
    private final JwtService jwtService;

    public TokenService(InvalidatedTokenRepository invalidatedTokenRepository,
            JwtService jwtService) {
        this.invalidatedTokenRepository = invalidatedTokenRepository;
        this.jwtService = jwtService;
    }

    public void invalidateToken(String token) {
        if (!invalidatedTokenRepository.existsByToken(token)) {
            Date expirationDate = jwtService.getExpirationDate(token);
            LocalDateTime expiry = expirationDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            InvalidatedToken invalidatedToken = new InvalidatedToken(token, expiry);
            invalidatedTokenRepository.save(invalidatedToken);
        }
    }

    public boolean isTokenValid(String token) {
        return !invalidatedTokenRepository.existsByToken(token) &&
                jwtService.validateToken(token);
    }

    @Scheduled(cron = "0 0 2 * * ?") // Каждый день в 2:00
    public void cleanupExpiredTokens() {
        invalidatedTokenRepository.deleteExpiredTokens(LocalDateTime.now());
    }

    public Optional<InvalidatedToken> findToken(String token) {
        return invalidatedTokenRepository.findByToken(token);
    }
}