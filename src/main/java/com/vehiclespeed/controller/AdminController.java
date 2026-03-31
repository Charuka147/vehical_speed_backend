package com.vehiclespeed.controller;

import com.vehiclespeed.dto.ApiResponse;
import com.vehiclespeed.dto.SpeedDto;
import com.vehiclespeed.dto.UserDto;
import com.vehiclespeed.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDto>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers()));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully", null));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<SpeedDto.CalculationResponse>>> getAllCalculations() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllCalculations()));
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCalculation(@PathVariable Long id) {
        adminService.deleteCalculation(id);
        return ResponseEntity.ok(ApiResponse.success("Calculation deleted successfully", null));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<SpeedDto.DashboardStats>> getGlobalStats() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getGlobalStats()));
    }
}
