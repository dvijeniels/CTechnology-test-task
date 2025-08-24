package com.example.paymentapi.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentResponse {
    private Long paymentId;
    private BigDecimal amount;
    private BigDecimal newBalance;
    private LocalDateTime timestamp;
    private String message;
    private boolean success;

    public PaymentResponse() {
    }

    public PaymentResponse(Long paymentId, BigDecimal amount, BigDecimal newBalance,
            LocalDateTime timestamp, String message, boolean success) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.newBalance = newBalance;
        this.timestamp = timestamp;
        this.message = message;
        this.success = success;
    }

    // Геттеры и сеттеры
    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }

    public void setNewBalance(BigDecimal newBalance) {
        this.newBalance = newBalance;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}