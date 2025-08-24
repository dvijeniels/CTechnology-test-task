package com.example.paymentapi.controller;

import com.example.paymentapi.dto.PaymentResponse;
import com.example.paymentapi.entity.Payment;
import com.example.paymentapi.service.JwtService;
import com.example.paymentapi.service.PaymentService;
import com.example.paymentapi.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;
    private final JwtService jwtService;

    public PaymentController(PaymentService paymentService,
            UserService userService,
            JwtService jwtService) {
        this.paymentService = paymentService;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> processPayment(@RequestHeader("Authorization") String authHeader) {
        String username = extractUsernameFromToken(authHeader);

        return userService.findByUsername(username)
                .map(user -> {
                    try {
                        Payment payment = paymentService.processPayment(user.getId());
                        return ResponseEntity.ok(createPaymentResponse(payment, "Payment processed successfully"));
                    } catch (RuntimeException e) {
                        return ResponseEntity.badRequest()
                                .body(new PaymentResponse(null, null, null, null, e.getMessage(), false));
                    }
                })
                .orElse(ResponseEntity.badRequest()
                        .body(new PaymentResponse(null, null, null, null, "User not found", false)));
    }

    @GetMapping("/history")
    public ResponseEntity<List<PaymentResponse>> getPaymentHistory(@RequestHeader("Authorization") String authHeader) {
        String username = extractUsernameFromToken(authHeader);

        return userService.findByUsername(username)
                .map(user -> {
                    List<Payment> payments = paymentService.getUserPaymentHistory(user.getId());
                    List<PaymentResponse> responses = payments.stream()
                            .map(payment -> createPaymentResponse(payment, ""))
                            .collect(Collectors.toList());
                    return ResponseEntity.ok(responses);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/balance")
    public ResponseEntity<PaymentResponse> getBalance(@RequestHeader("Authorization") String authHeader) {
        String username = extractUsernameFromToken(authHeader);

        return userService.findByUsername(username)
                .map(user -> {
                    BigDecimal balance = paymentService.getUserBalance(user.getId());
                    PaymentResponse response = new PaymentResponse();
                    response.setNewBalance(balance);
                    response.setMessage("Current balance");
                    response.setSuccess(true);
                    return ResponseEntity.ok(response);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private String extractUsernameFromToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtService.validateToken(token)) {
                return jwtService.extractUsername(token);
            }
        }
        throw new RuntimeException("Invalid or missing token");
    }

    private PaymentResponse createPaymentResponse(Payment payment, String message) {
        return new PaymentResponse(
                payment.getId(),
                payment.getAmount(),
                payment.getBalanceAfter(),
                payment.getTimestamp(),
                message,
                true);
    }
}