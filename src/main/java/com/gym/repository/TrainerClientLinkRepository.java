package com.gym.repository;

import com.gym.model.TrainerClientLink;
import com.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerClientLinkRepository extends JpaRepository<TrainerClientLink, Long> {
    
    List<TrainerClientLink> findByTrainerIdAndIsActiveTrue(Long trainerId);
    
    List<TrainerClientLink> findByClientIdAndIsActiveTrue(Long clientId);
    
    Optional<TrainerClientLink> findByTrainerIdAndClientIdAndIsActiveTrue(Long trainerId, Long clientId);
    
    @Query("SELECT tcl FROM TrainerClientLink tcl WHERE tcl.trainer.id = :trainerId AND tcl.isActive = true")
    List<TrainerClientLink> findActiveLinksByTrainer(Long trainerId);
    
    @Query("SELECT tcl.client FROM TrainerClientLink tcl WHERE tcl.trainer.id = :trainerId AND tcl.isActive = true")
    List<User> findClientsByTrainerId(Long trainerId);
    
    boolean existsByTrainerIdAndClientIdAndIsActiveTrue(Long trainerId, Long clientId);
}
