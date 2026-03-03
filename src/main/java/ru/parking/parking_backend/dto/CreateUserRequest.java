package ru.parking.parking_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotNull
    @Positive(message = "Telegram ID должен быть больше нуля")
    private Long telegramId;

    private String username;

    @NotNull
    @Positive(message = "Номер парковки должен быть больше нуля")
    private Integer parkingNumber;
}
