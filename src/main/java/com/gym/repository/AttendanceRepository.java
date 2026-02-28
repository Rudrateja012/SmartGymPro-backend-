package com.gym.repository;

import com.gym.model.Attendance;
import com.gym.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    List<Attendance> findByUserOrderByCheckInTimeDesc(User user);
    
    List<Attendance> findByUserIdOrderByCheckInTimeDesc(Long userId);
    
    @Query("SELECT a FROM Attendance a WHERE a.user.id = :userId AND a.checkInTime >= :startDate ORDER BY a.checkInTime DESC")
    List<Attendance> findByUserIdAndCheckInTimeAfter(Long userId, LocalDateTime startDate);
    
    @Query("SELECT a FROM Attendance a WHERE a.checkInTime >= :startDate")
    List<Attendance> findTodayAttendance(LocalDateTime startDate);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.checkInTime >= :startDate")
    long countTodayAttendance(LocalDateTime startDate);
    
    @Query("SELECT a FROM Attendance a WHERE a.user.id = :userId ORDER BY a.checkInTime DESC LIMIT 1")
    Optional<Attendance> findLatestAttendanceByUserId(Long userId);
    
    @Query("SELECT DISTINCT a.user FROM Attendance a WHERE a.checkInTime >= :startDate")
    List<User> findUsersWhoAttendedSince(LocalDateTime startDate);
    
    @Query("SELECT a.user.id, MAX(a.checkInTime) FROM Attendance a GROUP BY a.user.id")
    List<Object[]> findLastAttendanceTimeByUser();
    
    @Query("SELECT a FROM Attendance a WHERE a.qrToken = :token AND a.user.id = :userId AND a.checkInTime > :validSince")
    Optional<Attendance> findValidQRToken(String token, Long userId, LocalDateTime validSince);
}
