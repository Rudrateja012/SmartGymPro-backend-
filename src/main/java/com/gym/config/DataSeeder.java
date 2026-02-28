package com.gym.config;

import com.gym.model.Attendance;
import com.gym.model.User;
import com.gym.model.WeightLog;
import com.gym.repository.AttendanceRepository;
import com.gym.repository.UserRepository;
import com.gym.repository.WeightLogRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner initDatabase(
            UserRepository userRepository,
            AttendanceRepository attendanceRepository,
            WeightLogRepository weightLogRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            // Check if data already exists
            if (userRepository.count() > 0) {
                System.out.println("Database already seeded. Skipping...");
                return;
            }

            System.out.println("Seeding database with test data...");

            // Create Admin
            User admin = User.builder()
                    .email("admin@gym.com")
                    .password(passwordEncoder.encode("admin123"))
                    .firstName("Super")
                    .lastName("Admin")
                    .role(User.UserRole.ADMIN)
                    .phone("555-0001")
                    .isActive(true)
                    .build();

            // Create Trainer
            User trainer = User.builder()
                    .email("trainer@gym.com")
                    .password(passwordEncoder.encode("trainer123"))
                    .firstName("Fit")
                    .lastName("Pro")
                    .role(User.UserRole.TRAINER)
                    .phone("555-0002")
                    .isActive(true)
                    .build();

            // Create Client
            User client = User.builder()
                    .email("client@gym.com")
                    .password(passwordEncoder.encode("client123"))
                    .firstName("John")
                    .lastName("Doe")
                    .role(User.UserRole.CLIENT)
                    .phone("555-0003")
                    .targetWeight(new BigDecimal("75.0"))
                    .currentWeight(new BigDecimal("85.0"))
                    .isActive(true)
                    .build();

            userRepository.saveAll(List.of(admin, trainer, client));

            // Create some past attendance for client
            LocalDateTime now = LocalDateTime.now();
            Attendance att1 = new Attendance();
            att1.setUser(client);
            att1.setCheckInTime(now.minusDays(5).withHour(8).withMinute(0));
            att1.setCheckOutTime(now.minusDays(5).withHour(9).withMinute(30));
            att1.setMarkedBy(trainer);

            Attendance att2 = new Attendance();
            att2.setUser(client);
            att2.setCheckInTime(now.minusDays(3).withHour(17).withMinute(15));
            att2.setCheckOutTime(now.minusDays(3).withHour(18).withMinute(45));
            att2.setMarkedBy(trainer);

            Attendance att3 = new Attendance();
            att3.setUser(client);
            att3.setCheckInTime(now.minusDays(1).withHour(7).withMinute(30));
            att3.setCheckOutTime(now.minusDays(1).withHour(9).withMinute(0));
            att3.setMarkedBy(trainer);

            attendanceRepository.saveAll(List.of(att1, att2, att3));

            // Create some weight logs for client
            WeightLog log1 = new WeightLog();
            log1.setUser(client);
            log1.setWeight(new BigDecimal("88.5"));
            log1.setLoggedAt(now.minusDays(14));

            WeightLog log2 = new WeightLog();
            log2.setUser(client);
            log2.setWeight(new BigDecimal("86.2"));
            log2.setLoggedAt(now.minusDays(7));

            WeightLog log3 = new WeightLog();
            log3.setUser(client);
            log3.setWeight(new BigDecimal("85.0"));
            log3.setLoggedAt(now.minusDays(1));

            weightLogRepository.saveAll(List.of(log1, log2, log3));

            System.out.println("Test data seeding completed successfully.");
        };
    }
}
