package ru.parking.parking_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "outbox_message")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OutboxMessage {
    @Id
    @Column(name = "message_id", nullable = false, updatable = false)
    private UUID messageId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "telegram_id", nullable = false)
    private Long telegramId;

    @Column(name = "message_body", nullable = false)
    private String messageBody;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "next_retry_at", nullable = false)
    private LocalDateTime nextRetryAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "send_at")
    private LocalDateTime sendAt;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount = 0;

    @Column(name = "error_code", length = 20)
    private String errorCode;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "parking_number")
    private Integer parkingNumber;

    @Column(name = "cleaning_date")
    private LocalDate cleaningDate;

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.nextRetryAt = now;
        if (this.status == null) {
            this.status = OutboxStatuses.NEW;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

}
