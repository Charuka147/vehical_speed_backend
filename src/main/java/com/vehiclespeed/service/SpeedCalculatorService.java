package com.vehiclespeed.service;

import com.vehiclespeed.dto.SpeedDto;
import com.vehiclespeed.entity.SpeedCalculation;
import com.vehiclespeed.entity.User;
import com.vehiclespeed.entity.enums.VehicleType;
import com.vehiclespeed.exception.ResourceNotFoundException;
import com.vehiclespeed.repository.SpeedCalculationRepository;
import com.vehiclespeed.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpeedCalculatorService {

    private final SpeedCalculationRepository calculationRepository;
    private final UserRepository userRepository;

    @Transactional
    public SpeedDto.CalculationResponse calculateCarSpeed(SpeedDto.CarCalculationRequest request) {
        User user = getCurrentUser();

        // Car speed formula: base speed from engine capacity ratio * top speed
        double engineFactor = Math.min(request.getEngineCapacity() / 1000.0, 3.0);
        double calculatedSpeed = request.getTopSpeed() * (0.7 + (engineFactor * 0.1));
        calculatedSpeed = Math.min(calculatedSpeed, request.getTopSpeed());

        double scaleFactor = request.getScaleFactor() != null ? request.getScaleFactor() : 1.0;
        double scaledSpeed = calculatedSpeed * scaleFactor;

        SpeedCalculation calculation = SpeedCalculation.builder()
                .type(VehicleType.CAR)
                .speed(Math.round(calculatedSpeed * 100.0) / 100.0)
                .scaledSpeed(Math.round(scaledSpeed * 100.0) / 100.0)
                .scaleFactor(scaleFactor)
                .engineCapacity(request.getEngineCapacity())
                .topSpeed(request.getTopSpeed())
                .user(user)
                .build();

        calculationRepository.save(calculation);
        log.info("Car speed calculated for user {}: {} km/h", user.getUsername(), calculatedSpeed);

        return mapToResponse(calculation);
    }

    @Transactional
    public SpeedDto.CalculationResponse calculateBicycleSpeed(SpeedDto.BicycleCalculationRequest request) {
        User user = getCurrentUser();

        // Bicycle speed formula: gear efficiency * max pedal speed
        double gearEfficiency = 1.0 + (request.getGearCount() - 1) * 0.05;
        double calculatedSpeed = request.getMaxPedalSpeed() * Math.min(gearEfficiency, 1.5);

        double scaleFactor = request.getScaleFactor() != null ? request.getScaleFactor() : 1.0;
        double scaledSpeed = calculatedSpeed * scaleFactor;

        SpeedCalculation calculation = SpeedCalculation.builder()
                .type(VehicleType.BICYCLE)
                .speed(Math.round(calculatedSpeed * 100.0) / 100.0)
                .scaledSpeed(Math.round(scaledSpeed * 100.0) / 100.0)
                .scaleFactor(scaleFactor)
                .gearCount(request.getGearCount())
                .maxPedalSpeed(request.getMaxPedalSpeed())
                .user(user)
                .build();

        calculationRepository.save(calculation);
        log.info("Bicycle speed calculated for user {}: {} km/h", user.getUsername(), calculatedSpeed);

        return mapToResponse(calculation);
    }

    @Transactional(readOnly = true)
    public List<SpeedDto.CalculationResponse> getUserHistory() {
        User user = getCurrentUser();
        return calculationRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SpeedDto.DashboardStats getDashboardStats() {
        User user = getCurrentUser();
        long total = calculationRepository.countByUser(user);
        double avg = calculationRepository.findAverageSpeedByUser(user).orElse(0.0);
        long carCount = calculationRepository.findByUserOrderByCreatedAtDesc(user)
                .stream().filter(c -> c.getType() == VehicleType.CAR).count();
        long bicycleCount = total - carCount;

        return SpeedDto.DashboardStats.builder()
                .totalCalculations(total)
                .averageSpeed(Math.round(avg * 100.0) / 100.0)
                .carCount(carCount)
                .bicycleCount(bicycleCount)
                .maxSpeed(calculationRepository.findMaxSpeed().orElse(0.0))
                .minSpeed(calculationRepository.findMinSpeed().orElse(0.0))
                .build();
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }

    private SpeedDto.CalculationResponse mapToResponse(SpeedCalculation c) {
        return SpeedDto.CalculationResponse.builder()
                .id(c.getId())
                .type(c.getType())
                .speed(c.getSpeed())
                .scaledSpeed(c.getScaledSpeed())
                .scaleFactor(c.getScaleFactor())
                .engineCapacity(c.getEngineCapacity())
                .topSpeed(c.getTopSpeed())
                .gearCount(c.getGearCount())
                .maxPedalSpeed(c.getMaxPedalSpeed())
                .username(c.getUser().getUsername())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
