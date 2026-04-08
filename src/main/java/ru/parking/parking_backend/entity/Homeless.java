package ru.parking.parking_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "homeless")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Homeless {
    @Id
    @Column(name = "guid", nullable = false, updatable = false)
    private UUID guid = UUID.randomUUID();

    @Column(name = "telegram_file_id", nullable = false)
    private String telegramFileId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "chat_id", nullable = false)
    private Long chatId;

    @Column(name = "mime_type")
    private String mimeType;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "image", nullable = false, columnDefinition = "BYTEA")
    private byte[] image;

    @Column(name = "plate_number")
    private String plateNumber;

    @Column(name = "plate_parsed_auto")
    private Boolean plateParsedAuto;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}
