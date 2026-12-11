package com.autoxpress.service;

import com.autoxpress.dto.LoginRequest;
import com.autoxpress.dto.LoginResponse;
import com.autoxpress.entity.User;
import com.autoxpress.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class AuthService {
    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public LoginResponse login(LoginRequest req) {
        if (req.username() == null || req.username().isBlank() || req.password() == null || req.password().isBlank())
            throw new IllegalArgumentException("Username and password are required");
        User user = userRepository.findByUsernameAndActiveTrue(req.username().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
        String hash = sha256(req.password());
        if (!hash.equalsIgnoreCase(user.getPasswordHash()))
            throw new IllegalArgumentException("Invalid username or password");
        return new LoginResponse(user.getUserId(), user.getUsername(), user.getFullName(), user.getRole());
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}

