package com.vehiclespeed.service;

import com.vehiclespeed.dto.SpeedDto;
import com.vehiclespeed.dto.UserDto;
import com.vehiclespeed.exception.ResourceNotFoundException;
import com.vehiclespeed.repository.SpeedCalculationRepository;
import com.vehiclespeed.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final UserRepository userRepository;
    private final SpeedCalculationRepository calculationRepository;

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> UserDto.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .email(user.getEmail())
                        .role(user.getRole().name())
                        .enabled(user.isEnabled())
                        .createdAt(user.getCreatedAt())
                        .calculationCount(calculationRepository.countCalculationsByUser(user))
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SpeedDto.CalculationResponse> getAllCalculations() {
        return calculationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(c -> SpeedDto.CalculationResponse.builder()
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
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SpeedDto.DashboardStats getGlobalStats() {
        long total = calculationRepository.count();
        double avg = calculationRepository.findAverageSpeed().orElse(0.0);
        long carCount = calculationRepository.countByType(com.vehiclespeed.entity.enums.VehicleType.CAR);
        long bicycleCount = calculationRepository.countByType(com.vehiclespeed.entity.enums.VehicleType.BICYCLE);

        return SpeedDto.DashboardStats.builder()
                .totalCalculations(total)
                .averageSpeed(Math.round(avg * 100.0) / 100.0)
                .carCount(carCount)
                .bicycleCount(bicycleCount)
                .maxSpeed(calculationRepository.findMaxSpeed().orElse(0.0))
                .minSpeed(calculationRepository.findMinSpeed().orElse(0.0))
                .build();
    }

    @Transactional
    public void deleteCalculation(Long id) {
        if (!calculationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Calculation not found with id: " + id);
        }
        calculationRepository.deleteById(id);
        log.info("Admin deleted calculation with id: {}", id);
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
        log.info("Admin deleted user with id: {}", id);
    }
}
