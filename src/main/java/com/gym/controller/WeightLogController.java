package com.gym.controller;

import com.gym.dto.PredictionResponse;
import com.gym.dto.WeightLogRequest;
import com.gym.model.User;
import com.gym.model.WeightLog;
import com.gym.service.WeightLogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.security.core.userdetails.UserDetails;
import com.gym.repository.UserRepository;

@RestController
@RequestMapping("/api/weight-logs")
public class WeightLogController {

    private final WeightLogService weightLogService;
    private final UserRepository userRepository;

    public WeightLogController(WeightLogService weightLogService, UserRepository userRepository) {
        this.weightLogService = weightLogService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<WeightLog> logWeight(@AuthenticationPrincipal UserDetails userDetails,
            @RequestBody @Valid WeightLogRequest request) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(weightLogService.logWeight(user.getId(), request));
    }

    @GetMapping("/my-logs")
    public ResponseEntity<List<WeightLog>> getMyWeightLogs(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(weightLogService.getUserWeightLogs(user.getId()));
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<WeightLog>> getClientWeightLogs(@PathVariable Long clientId) {
        return ResponseEntity.ok(weightLogService.getUserWeightLogs(clientId));
    }

    @GetMapping("/prediction/{userId}")
    public ResponseEntity<PredictionResponse> getPrediction(@PathVariable Long userId) {
        return ResponseEntity.ok(weightLogService.getPrediction(userId));
    }
}
