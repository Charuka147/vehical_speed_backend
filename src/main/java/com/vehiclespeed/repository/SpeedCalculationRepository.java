package com.vehiclespeed.repository;

import com.vehiclespeed.entity.SpeedCalculation;
import com.vehiclespeed.entity.User;
import com.vehiclespeed.entity.enums.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SpeedCalculationRepository extends JpaRepository<SpeedCalculation, Long> {

    List<SpeedCalculation> findByUserOrderByCreatedAtDesc(User user);

    List<SpeedCalculation> findAllByOrderByCreatedAtDesc();

    long countByUser(User user);

    long countByType(VehicleType type);

    @Query("SELECT AVG(s.speed) FROM SpeedCalculation s")
    Optional<Double> findAverageSpeed();

    @Query("SELECT AVG(s.speed) FROM SpeedCalculation s WHERE s.user = :user")
    Optional<Double> findAverageSpeedByUser(User user);

    @Query("SELECT MAX(s.speed) FROM SpeedCalculation s")
    Optional<Double> findMaxSpeed();

    @Query("SELECT MIN(s.speed) FROM SpeedCalculation s")
    Optional<Double> findMinSpeed();

    @Query("SELECT COUNT(s) FROM SpeedCalculation s WHERE s.user = :user")
    Long countCalculationsByUser(User user);
}
