package com.example.paymentapi.controller;

import com.example.paymentapi.dto.AuthResponse;
import com.example.paymentapi.dto.LoginRequest;
import com.example.paymentapi.service.AuthService;
import com.example.paymentapi.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request) {
        String ipAddress = getClientIpAddress(request);

        return authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword(), ipAddress)
                .map(token -> ResponseEntity.ok(new AuthResponse(token, "Login successful", true)))
                .orElse(ResponseEntity.badRequest()
                        .body(new AuthResponse(null, "Invalid credentials", false)));
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthResponse> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            tokenService.invalidateToken(token);
            return ResponseEntity.ok(new AuthResponse(null, "Logout successful", true));
        }
        return ResponseEntity.badRequest()
                .body(new AuthResponse(null, "Invalid token", false));
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}