package com.gym.controller;

import com.gym.dto.QRCodeResponse;
import com.gym.service.QRService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qr")
public class QRController {

    private final QRService qrService;

    public QRController(QRService qrService) {
        this.qrService = qrService;
    }

    @GetMapping("/generate")
    public ResponseEntity<QRCodeResponse> generateQRCode(@RequestParam Long userId) {
        return ResponseEntity.ok(qrService.generateQRCode(userId));
    }

    @GetMapping("/validate/{token}")
    public ResponseEntity<Boolean> validateToken(@PathVariable String token, @RequestParam Long userId) {
        return ResponseEntity.ok(qrService.validateToken(token, userId));
    }
}
