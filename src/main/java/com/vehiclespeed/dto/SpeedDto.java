package com.vehiclespeed.dto;

import com.vehiclespeed.entity.enums.VehicleType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class SpeedDto {

    @Data
    public static class CarCalculationRequest {
        @NotNull(message = "Engine capacity is required")
        @Positive(message = "Engine capacity must be positive")
        private Integer engineCapacity;

        @NotNull(message = "Top speed is required")
        @Positive(message = "Top speed must be positive")
        private Double topSpeed;

        private Double scaleFactor;
    }

    @Data
    public static class BicycleCalculationRequest {
        @NotNull(message = "Gear count is required")
        @Positive(message = "Gear count must be positive")
        private Integer gearCount;

        @NotNull(message = "Max pedal speed is required")
        @Positive(message = "Max pedal speed must be positive")
        private Double maxPedalSpeed;

        private Double scaleFactor;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CalculationResponse {
        private Long id;
        private VehicleType type;
        private Double speed;
        private Double scaledSpeed;
        private Double scaleFactor;
        private Integer engineCapacity;
        private Double topSpeed;
        private Integer gearCount;
        private Double maxPedalSpeed;
        private String username;
        private LocalDateTime createdAt;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class DashboardStats {
        private Long totalCalculations;
        private Double averageSpeed;
        private Long carCount;
        private Long bicycleCount;
        private Double maxSpeed;
        private Double minSpeed;
    }
}
