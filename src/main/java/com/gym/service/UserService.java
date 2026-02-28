package com.gym.service;

import com.gym.dto.UserResponse;
import com.gym.model.User;
import com.gym.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        return mapToUserResponse(user);
    }

    public User getUserEntityById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    public List<UserResponse> getTrainers() {
        return userRepository.findByRole(User.UserRole.TRAINER).stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public List<UserResponse> getClients() {
        return userRepository.findActiveClients().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());
    }

    public long countActiveClients() {
        return userRepository.countActiveClients();
    }

    public long countActiveTrainers() {
        return userRepository.countActiveTrainers();
    }

    public UserResponse updateUser(Long id, UserResponse updatedUser) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (updatedUser.getFirstName() != null) {
            user.setFirstName(updatedUser.getFirstName());
        }
        if (updatedUser.getLastName() != null) {
            user.setLastName(updatedUser.getLastName());
        }
        if (updatedUser.getPhone() != null) {
            user.setPhone(updatedUser.getPhone());
        }
        if (updatedUser.getTargetWeight() != null) {
            user.setTargetWeight(updatedUser.getTargetWeight());
        }
        if (updatedUser.getCurrentWeight() != null) {
            user.setCurrentWeight(updatedUser.getCurrentWeight());
        }

        userRepository.save(user);
        return mapToUserResponse(user);
    }

    private UserResponse mapToUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setRole(user.getRole().name());
        response.setPhone(user.getPhone());
        response.setProfileImageUrl(user.getProfileImageUrl());
        response.setTargetWeight(user.getTargetWeight());
        response.setCurrentWeight(user.getCurrentWeight());
        response.setIsActive(user.getIsActive());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}
