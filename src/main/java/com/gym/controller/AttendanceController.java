package com.gym.controller;

import com.gym.dto.AttendanceRequest;
import com.gym.model.Attendance;
import com.gym.model.User;
import com.gym.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/mark")
    @PreAuthorize("hasRole('TRAINER') or hasRole('ADMIN')")
    public ResponseEntity<Attendance> markAttendance(@Valid @RequestBody AttendanceRequest request) {
        Attendance attendance = attendanceService.markAttendance(request);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasRole('TRAINER') or hasRole('ADMIN')")
    public ResponseEntity<List<Attendance>> getClientAttendance(@PathVariable Long clientId) {
        return ResponseEntity.ok(attendanceService.getUserAttendance(clientId));
    }

    @GetMapping("/today-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getTodayStats() {
        return ResponseEntity.ok(attendanceService.getTodayStats());
    }

    @GetMapping("/at-risk-clients")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAtRiskClients() {
        return ResponseEntity.ok(attendanceService.getAtRiskClients());
    }
}
