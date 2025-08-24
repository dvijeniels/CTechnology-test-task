package com.example.paymentapi.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "invalidated_tokens")
public class InvalidatedToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "token", nullable = false, unique = true, length = 500)
    private String token;

    @Column(name = "invalidated_at", nullable = false)
    private LocalDateTime invalidatedAt;

    @Column(name = "expiration_date", nullable = false)
    private LocalDateTime expirationDate;

    public InvalidatedToken() {
    }

    public InvalidatedToken(String token, LocalDateTime expirationDate) {
        this.token = token;
        this.invalidatedAt = LocalDateTime.now();
        this.expirationDate = expirationDate;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getInvalidatedAt() {
        return invalidatedAt;
    }

    public void setInvalidatedAt(LocalDateTime invalidatedAt) {
        this.invalidatedAt = invalidatedAt;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    @Override
    public String toString() {
        return "InvalidatedToken{" +
                "id=" + id +
                ", token='" + token.substring(0, 20) + "...'" + // Для безопасности
                ", invalidatedAt=" + invalidatedAt +
                ", expirationDate=" + expirationDate +
                '}';
    }
}