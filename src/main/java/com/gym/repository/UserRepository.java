package com.gym.repository;

import com.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
    
    List<User> findByRole(User.UserRole role);
    
    List<User> findByIsActiveTrue();
    
    @Query("SELECT u FROM User u WHERE u.role = 'CLIENT' AND u.isActive = true")
    List<User> findActiveClients();
    
    @Query("SELECT u FROM User u WHERE u.role = 'TRAINER' AND u.isActive = true")
    List<User> findActiveTrainers();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'CLIENT' AND u.isActive = true")
    long countActiveClients();
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'TRAINER' AND u.isActive = true")
    long countActiveTrainers();
}
