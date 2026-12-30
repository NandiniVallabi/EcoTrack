package com.ecotrack.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JPA entity representing a single carbon footprint activity entry.
 *
 * Indexed on userName for fast history lookups — userName is the primary
 * query dimension in this application (no authentication foreign key yet).
 */
@Data
@NoArgsConstructor
@Entity
@Table(
    name = "activity",
    indexes = {
        @Index(name = "idx_activity_username", columnList = "userName")
    }
)
public class Activity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "User name is required")
    @Column(nullable = false)
    private String userName;

    @NotNull
    @Min(value = 0, message = "Electricity units cannot be negative")
    @Column(nullable = false)
    private Integer electricityUnits;

    @NotBlank
    @Column(nullable = false)
    private String vehicleType;

    @NotNull
    @Min(value = 0, message = "Distance cannot be negative")
    @Column(nullable = false)
    private Double distanceTravelled;

    @NotBlank
    @Column(nullable = false)
    private String foodType;

    private Double carbonEmission;

    private Integer carbonScore;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
