package com.gym.controller;

import com.gym.dto.UserResponse;
import com.gym.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @RequestBody UserResponse updatedUser) {
        return ResponseEntity.ok(userService.updateUser(id, updatedUser));
    }

    @GetMapping("/trainers")
    public ResponseEntity<List<UserResponse>> getTrainers() {
        return ResponseEntity.ok(userService.getTrainers());
    }

    @GetMapping("/clients")
    public ResponseEntity<List<UserResponse>> getClients() {
        return ResponseEntity.ok(userService.getClients());
    }

    @GetMapping("/stats/clients-count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getActiveClientsCount() {
        return ResponseEntity.ok(userService.countActiveClients());
    }

    @GetMapping("/stats/trainers-count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Long> getActiveTrainersCount() {
        return ResponseEntity.ok(userService.countActiveTrainers());
    }
}
