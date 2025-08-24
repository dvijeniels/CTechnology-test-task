package com.example.paymentapi.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "login_attempts")
public class LoginAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ip_address", nullable = false, length = 45)
    private String ipAddress;

    @Column(name = "username", nullable = false, length = 50)
    private String username;

    @Column(name = "attempt_time", nullable = false)
    private LocalDateTime attemptTime;

    @Column(name = "successful", nullable = false)
    private Boolean successful;

    public LoginAttempt() {
    }

    public LoginAttempt(String ipAddress, String username, Boolean successful) {
        this.ipAddress = ipAddress;
        this.username = username;
        this.attemptTime = LocalDateTime.now();
        this.successful = successful;
    }

    // Геттеры и сеттеры
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getAttemptTime() {
        return attemptTime;
    }

    public void setAttemptTime(LocalDateTime attemptTime) {
        this.attemptTime = attemptTime;
    }

    public Boolean getSuccessful() {
        return successful;
    }

    public void setSuccessful(Boolean successful) {
        this.successful = successful;
    }

    @Override
    public String toString() {
        return "LoginAttempt{" +
                "id=" + id +
                ", ipAddress='" + ipAddress + '\'' +
                ", username='" + username + '\'' +
                ", attemptTime=" + attemptTime +
                ", successful=" + successful +
                '}';
    }
}