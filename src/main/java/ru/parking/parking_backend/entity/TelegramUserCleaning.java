package ru.parking.parking_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "telegram_user_cleaning",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_notification",
                columnNames = {
                        "telegram_user_id",
                        "cleaning_plan_id",
                        "parking_number"
                }
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TelegramUserCleaning {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "telegram_user_id", nullable = false)
    private TelegramUser telegramUser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cleaning_plan_id", nullable = false)
    private CleaningPlan cleaningPlan;

    @Column(name = "telegram_id", nullable = false)
    private Long telegramId;

    @Column(name = "parking_number", nullable = false)
    private Integer parkingNumber;

    @Column(name = "cleaning_date", nullable = false)
    private LocalDate cleaningDate;
}
