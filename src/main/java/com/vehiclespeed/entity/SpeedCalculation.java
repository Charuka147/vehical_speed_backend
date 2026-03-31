package com.vehiclespeed.entity;

import com.vehiclespeed.entity.enums.VehicleType;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "speed_calculations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class SpeedCalculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type;

    @Column(nullable = false)
    private Double speed;

    @Column
    private Double scaledSpeed;

    @Column
    private Double scaleFactor;

    // Car-specific
    @Column
    private Integer engineCapacity;

    @Column
    private Double topSpeed;

    // Bicycle-specific
    @Column
    private Integer gearCount;

    @Column
    private Double maxPedalSpeed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
