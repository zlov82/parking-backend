package ru.parking.parking_backend.dto;

import lombok.Data;

@Data
public class CreateUserResponse {
    private Long telegramId;
    private String username;
    private Integer parkingNumber;

}
