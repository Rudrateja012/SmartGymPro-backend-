package com.gym.service;

import com.gym.dto.AttendanceRequest;
import com.gym.model.Attendance;
import com.gym.model.User;
import com.gym.repository.AttendanceRepository;
import com.gym.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final QRService qrService;

    public AttendanceService(AttendanceRepository attendanceRepository, 
                            UserRepository userRepository, 
                            QRService qrService) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.qrService = qrService;
    }

    public Attendance markAttendance(AttendanceRequest request) {
        // Validate client
        User client = userRepository.findById(request.getClientId())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        // Validate trainer
        User trainer = userRepository.findById(request.getTrainerId())
                .orElseThrow(() -> new RuntimeException("Trainer not found"));

        // Validate QR token
        if (!qrService.validateToken(request.getQrToken(), request.getClientId())) {
            throw new RuntimeException("Invalid or expired QR token");
        }

        // Create attendance record
        Attendance attendance = Attendance.builder()
                .user(client)
                .checkInTime(LocalDateTime.now())
                .qrToken(request.getQrToken())
                .markedBy(trainer)
                .build();

        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getUserAttendance(Long userId) {
        return attendanceRepository.findByUserIdOrderByCheckInTimeDesc(userId);
    }

    public List<Attendance> getUserAttendanceSince(Long userId, LocalDateTime since) {
        return attendanceRepository.findByUserIdAndCheckInTimeAfter(userId, since);
    }

    public List<Attendance> getTodayAttendance() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return attendanceRepository.findTodayAttendance(startOfDay);
    }

    public long countTodayAttendance() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        return attendanceRepository.countTodayAttendance(startOfDay);
    }

    public Map<String, Object> getTodayStats() {
        long todayCount = countTodayAttendance();
        long totalClients = userRepository.countActiveClients();
        
        double attendanceRate = totalClients > 0 ? (double) todayCount / totalClients * 100 : 0;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("todayScans", todayCount);
        stats.put("totalClients", totalClients);
        stats.put("attendanceRate", attendanceRate);
        
        return stats;
    }

    public List<User> getAtRiskClients() {
        LocalDateTime thirtyDaysAgo = LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime threeDaysAgo = LocalDate.now().minusDays(3).atStartOfDay();
        
        List<User> allClients = userRepository.findActiveClients();
        
        return allClients.stream()
                .filter(client -> {
                    List<Attendance> recentAttendance = attendanceRepository.findByUserIdAndCheckInTimeAfter(
                            client.getId(), thirtyDaysAgo);
                    
                    if (recentAttendance.isEmpty()) {
                        return true; // At risk - no attendance at all
                    }
                    
                    // Check last attendance
                    Attendance lastAttendance = recentAttendance.get(0);
                    return lastAttendance.getCheckInTime().isBefore(threeDaysAgo);
                })
                .collect(Collectors.toList());
    }

    public double getAttendanceRate(Long userId, int days) {
        LocalDateTime since = LocalDate.now().minusDays(days).atStartOfDay();
        List<Attendance> attendanceList = attendanceRepository.findByUserIdAndCheckInTimeAfter(userId, since);
        
        if (days == 0) return 0;
        return (double) attendanceList.size() / days * 100;
    }
}
