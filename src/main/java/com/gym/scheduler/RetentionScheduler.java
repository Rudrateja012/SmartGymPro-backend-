package com.gym.scheduler;

import com.gym.model.User;
import com.gym.repository.AttendanceRepository;
import com.gym.repository.UserRepository;
import com.gym.service.EmailService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class RetentionScheduler {

    private final UserRepository userRepository;
    private final AttendanceRepository attendanceRepository;
    private final EmailService emailService;

    public RetentionScheduler(UserRepository userRepository, 
                             AttendanceRepository attendanceRepository,
                             EmailService emailService) {
        this.userRepository = userRepository;
        this.attendanceRepository = attendanceRepository;
        this.emailService = emailService;
    }

    @Scheduled(cron = "0 0 0 * * *") // Runs at midnight every day
    public void sendRetentionEmails() {
        System.out.println("Running retention email job...");
        
        LocalDateTime threeDaysAgo = LocalDate.now().minusDays(3).atStartOfDay();
        List<User> allClients = userRepository.findActiveClients();
        
        List<User> usersToEmail = new ArrayList<>();
        
        for (User client : allClients) {
            var lastAttendance = attendanceRepository.findLatestAttendanceByUserId(client.getId());
            
            if (lastAttendance.isEmpty()) {
                // Never attended - send email
                usersToEmail.add(client);
            } else if (lastAttendance.get().getCheckInTime().isBefore(threeDaysAgo)) {
                // Hasn't attended in more than 3 days
                usersToEmail.add(client);
            }
        }
        
        if (!usersToEmail.isEmpty()) {
            emailService.sendBulkRetentionEmails(usersToEmail, 3);
            System.out.println("Sent retention emails to " + usersToEmail.size() + " users");
        } else {
            System.out.println("No users need retention emails");
        }
    }
}
