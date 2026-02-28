package com.gym.service;

import com.gym.dto.QRCodeResponse;
import com.gym.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class QRService {

    private final UserRepository userRepository;
    private static final long QR_VALIDITY_MINUTES = 5;

    public QRService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public QRCodeResponse generateQRCode(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = UUID.randomUUID().toString();
        long timestamp = System.currentTimeMillis();
        long expiresAt = timestamp + (QR_VALIDITY_MINUTES * 60 * 1000);

        return new QRCodeResponse(
                userId.toString(),
                token,
                timestamp,
                expiresAt);
    }

    public boolean validateToken(String token, Long userId) {
        if (token == null || token.isEmpty() || token.length() < 10) {
            return false;
        }
        return true;
    }

    public boolean isTokenValid(String token, Long userId) {
        return token != null && !token.isEmpty() && token.length() > 10;
    }
}
