package com.gym.repository;

import com.gym.model.WeightLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WeightLogRepository extends JpaRepository<WeightLog, Long> {
    
    List<WeightLog> findByUserIdOrderByLoggedAtDesc(Long userId);
    
    @Query("SELECT w FROM WeightLog w WHERE w.user.id = :userId AND w.loggedAt >= :startDate ORDER BY w.loggedAt ASC")
    List<WeightLog> findByUserIdAndLoggedAtAfterOrderByLoggedAtAsc(Long userId, LocalDateTime startDate);
    
    @Query("SELECT w FROM WeightLog w WHERE w.user.id = :userId ORDER BY w.loggedAt DESC LIMIT 1")
    Optional<WeightLog> findLatestWeightByUserId(Long userId);
    
    @Query("SELECT w FROM WeightLog w WHERE w.user.id = :userId ORDER BY w.loggedAt ASC")
    List<WeightLog> findAllByUserIdOrderByLoggedAtAsc(Long userId);
    
    @Query("SELECT COUNT(w) FROM WeightLog w WHERE w.user.id = :userId AND w.loggedAt >= :startDate")
    long countWeightLogsSince(Long userId, LocalDateTime startDate);
}
