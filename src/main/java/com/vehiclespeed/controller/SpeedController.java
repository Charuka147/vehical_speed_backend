package com.vehiclespeed.controller;

import com.vehiclespeed.dto.ApiResponse;
import com.vehiclespeed.dto.SpeedDto;
import com.vehiclespeed.service.SpeedCalculatorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/speed")
@RequiredArgsConstructor
public class SpeedController {

    private final SpeedCalculatorService speedCalculatorService;

    @PostMapping("/calculate/car")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<SpeedDto.CalculationResponse>> calculateCarSpeed(
            @Valid @RequestBody SpeedDto.CarCalculationRequest request) {
        SpeedDto.CalculationResponse response = speedCalculatorService.calculateCarSpeed(request);
        return ResponseEntity.ok(ApiResponse.success("Car speed calculated", response));
    }

    @PostMapping("/calculate/bicycle")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<SpeedDto.CalculationResponse>> calculateBicycleSpeed(
            @Valid @RequestBody SpeedDto.BicycleCalculationRequest request) {
        SpeedDto.CalculationResponse response = speedCalculatorService.calculateBicycleSpeed(request);
        return ResponseEntity.ok(ApiResponse.success("Bicycle speed calculated", response));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<List<SpeedDto.CalculationResponse>>> getUserHistory() {
        List<SpeedDto.CalculationResponse> history = speedCalculatorService.getUserHistory();
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<ApiResponse<SpeedDto.DashboardStats>> getDashboardStats() {
        SpeedDto.DashboardStats stats = speedCalculatorService.getDashboardStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
