package com.gym.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PredictionResponse {
    private BigDecimal currentWeight;
    private BigDecimal targetWeight;
    private BigDecimal predictedWeight;
    private BigDecimal slope;
    private BigDecimal intercept;
    private Double attendanceRate;
    private Integer daysToGoal;
    private LocalDate estimatedGoalDate;
    private String status;
    private List<WeightDataPoint> historicalData;
    private List<WeightDataPoint> predictedData;

    public PredictionResponse() {
        this.historicalData = new ArrayList<>();
        this.predictedData = new ArrayList<>();
    }

    public BigDecimal getCurrentWeight() {
        return currentWeight;
    }

    public void setCurrentWeight(BigDecimal currentWeight) {
        this.currentWeight = currentWeight;
    }

    public BigDecimal getTargetWeight() {
        return targetWeight;
    }

    public void setTargetWeight(BigDecimal targetWeight) {
        this.targetWeight = targetWeight;
    }

    public BigDecimal getPredictedWeight() {
        return predictedWeight;
    }

    public void setPredictedWeight(BigDecimal predictedWeight) {
        this.predictedWeight = predictedWeight;
    }

    public BigDecimal getSlope() {
        return slope;
    }

    public void setSlope(BigDecimal slope) {
        this.slope = slope;
    }

    public BigDecimal getIntercept() {
        return intercept;
    }

    public void setIntercept(BigDecimal intercept) {
        this.intercept = intercept;
    }

    public Double getAttendanceRate() {
        return attendanceRate;
    }

    public void setAttendanceRate(Double attendanceRate) {
        this.attendanceRate = attendanceRate;
    }

    public Integer getDaysToGoal() {
        return daysToGoal;
    }

    public void setDaysToGoal(Integer daysToGoal) {
        this.daysToGoal = daysToGoal;
    }

    public LocalDate getEstimatedGoalDate() {
        return estimatedGoalDate;
    }

    public void setEstimatedGoalDate(LocalDate estimatedGoalDate) {
        this.estimatedGoalDate = estimatedGoalDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<WeightDataPoint> getHistoricalData() {
        return historicalData;
    }

    public void setHistoricalData(List<WeightDataPoint> historicalData) {
        this.historicalData = historicalData;
    }

    public List<WeightDataPoint> getPredictedData() {
        return predictedData;
    }

    public void setPredictedData(List<WeightDataPoint> predictedData) {
        this.predictedData = predictedData;
    }

    public static class WeightDataPoint {
        private LocalDate date;
        private BigDecimal weight;
        private Boolean isPredicted;

        public WeightDataPoint() {}

        public WeightDataPoint(LocalDate date, BigDecimal weight, Boolean isPredicted) {
            this.date = date;
            this.weight = weight;
            this.isPredicted = isPredicted;
        }

        public LocalDate getDate() {
            return date;
        }

        public void setDate(LocalDate date) {
            this.date = date;
        }

        public BigDecimal getWeight() {
            return weight;
        }

        public void setWeight(BigDecimal weight) {
            this.weight = weight;
        }

        public Boolean getIsPredicted() {
            return isPredicted;
        }

        public void setIsPredicted(Boolean isPredicted) {
            this.isPredicted = isPredicted;
        }
    }
}
