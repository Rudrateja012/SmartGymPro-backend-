package com.gym.service;

import com.gym.dto.PredictionResponse;
import com.gym.dto.WeightLogRequest;
import com.gym.model.WeightLog;
import com.gym.model.User;
import com.gym.repository.UserRepository;
import com.gym.repository.WeightLogRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeightLogService {

    private final WeightLogRepository weightLogRepository;
    private final UserRepository userRepository;
    private final AttendanceService attendanceService;

    public WeightLogService(WeightLogRepository weightLogRepository, 
                           UserRepository userRepository,
                           AttendanceService attendanceService) {
        this.weightLogRepository = weightLogRepository;
        this.userRepository = userRepository;
        this.attendanceService = attendanceService;
    }

    public WeightLog logWeight(Long userId, WeightLogRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        WeightLog weightLog = WeightLog.builder()
                .user(user)
                .weight(request.getWeight())
                .build();

        WeightLog saved = weightLogRepository.save(weightLog);

        user.setCurrentWeight(request.getWeight());
        userRepository.save(user);

        return saved;
    }

    public List<WeightLog> getUserWeightLogs(Long userId) {
        return weightLogRepository.findByUserIdOrderByLoggedAtDesc(userId);
    }

    public WeightLog getLatestWeight(Long userId) {
        return weightLogRepository.findLatestWeightByUserId(userId)
                .orElse(null);
    }

    public PredictionResponse getPrediction(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getTargetWeight() == null || user.getCurrentWeight() == null) {
            throw new RuntimeException("User must have target and current weight set");
        }

        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<WeightLog> weightLogs = weightLogRepository.findByUserIdAndLoggedAtAfterOrderByLoggedAtAsc(
                userId, thirtyDaysAgo);

        double attendanceRate = attendanceService.getAttendanceRate(userId, 30);

        double[] regression = calculateLinearRegression(weightLogs, attendanceRate);
        double slope = regression[0];
        double intercept = regression[1];

        List<PredictionResponse.WeightDataPoint> historicalData = new ArrayList<>();
        for (WeightLog log : weightLogs) {
            LocalDate date = log.getLoggedAt().toLocalDate();
            historicalData.add(new PredictionResponse.WeightDataPoint(
                    date, log.getWeight(), false));
        }

        List<PredictionResponse.WeightDataPoint> predictedData = new ArrayList<>();
        BigDecimal lastWeight = user.getCurrentWeight();
        BigDecimal targetWeight = user.getTargetWeight();
        
        int daysToGoal = calculateDaysToGoal(lastWeight, targetWeight, slope);
        LocalDate estimatedGoalDate = daysToGoal > 0 ? 
                LocalDate.now().plusDays(daysToGoal) : null;

        for (int i = 1; i <= 30; i++) {
            LocalDate date = LocalDate.now().plusDays(i);
            double predictedWeight = slope * (30 + i) + intercept;
            predictedWeight = Math.max(predictedWeight, targetWeight.doubleValue() - 5);
            
            predictedData.add(new PredictionResponse.WeightDataPoint(
                    date, BigDecimal.valueOf(predictedWeight).setScale(2, RoundingMode.HALF_UP), true));
        }

        String status = determineStatus(attendanceRate, slope, user.getCurrentWeight(), user.getTargetWeight());

        PredictionResponse response = new PredictionResponse();
        response.setCurrentWeight(user.getCurrentWeight());
        response.setTargetWeight(user.getTargetWeight());
        response.setSlope(BigDecimal.valueOf(slope).setScale(4, RoundingMode.HALF_UP));
        response.setIntercept(BigDecimal.valueOf(intercept).setScale(2, RoundingMode.HALF_UP));
        response.setAttendanceRate(attendanceRate);
        response.setDaysToGoal(daysToGoal);
        response.setEstimatedGoalDate(estimatedGoalDate);
        response.setStatus(status);
        response.setHistoricalData(historicalData);
        response.setPredictedData(predictedData);
        
        if (!predictedData.isEmpty()) {
            response.setPredictedWeight(predictedData.get(predictedData.size() - 1).getWeight());
        }

        return response;
    }

    private double[] calculateLinearRegression(List<WeightLog> weightLogs, double attendanceRate) {
        if (weightLogs.size() < 2) {
            double baseSlope;
            if (attendanceRate >= 80) {
                baseSlope = -0.15;
            } else if (attendanceRate >= 50) {
                baseSlope = -0.08;
            } else {
                baseSlope = -0.03;
            }
            
            return new double[]{baseSlope, weightLogs.isEmpty() ? 0 : weightLogs.get(0).getWeight().doubleValue()};
        }

        int n = weightLogs.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        
        LocalDate startDate = weightLogs.get(0).getLoggedAt().toLocalDate();
        
        for (WeightLog log : weightLogs) {
            long days = ChronoUnit.DAYS.between(startDate, log.getLoggedAt().toLocalDate());
            double x = days;
            double y = log.getWeight().doubleValue();
            
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (denominator == 0) {
            return new double[]{-0.05, sumY / n};
        }

        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;

        double attendanceMultiplier = 1.0;
        if (attendanceRate >= 80) {
            attendanceMultiplier = 1.3;
        } else if (attendanceRate >= 50) {
            attendanceMultiplier = 1.0;
        } else {
            attendanceMultiplier = 0.7;
        }

        if (slope > 0) {
            slope = -slope * attendanceMultiplier;
        } else {
            slope = slope * attendanceMultiplier;
        }

        return new double[]{slope, intercept};
    }

    private int calculateDaysToGoal(BigDecimal currentWeight, BigDecimal targetWeight, double slope) {
        if (slope >= 0) {
            return -1;
        }

        double diff = currentWeight.subtract(targetWeight).doubleValue();
        if (diff <= 0) {
            return 0;
        }

        return (int) Math.ceil(diff / Math.abs(slope));
    }

    private String determineStatus(double attendanceRate, double slope, BigDecimal currentWeight, BigDecimal targetWeight) {
        if (attendanceRate < 40) {
            return "AT_RISK";
        } else if (attendanceRate < 60) {
            return "FALLING_BEHIND";
        } else if (attendanceRate >= 80 && slope < 0) {
            return "ON_TRACK";
        } else if (attendanceRate >= 60) {
            return "FALLING_BEHIND";
        }
        
        return "AT_RISK";
    }
}
