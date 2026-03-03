package ru.parking.parking_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "cleaning_plan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CleaningPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cleaning_date", nullable = false, unique = true)
    private LocalDate cleaningDate;

    @Column(name = "parking_from", nullable = false)
    private Integer parkingFrom;

    @Column(name = "parking_to", nullable = false)
    private Integer parkingTo;

    @Column(columnDefinition = "TEXT")
    private String comment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
