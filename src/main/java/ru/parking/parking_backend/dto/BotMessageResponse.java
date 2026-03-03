package ru.parking.parking_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BotMessageResponse {
    private String status;
    private Integer code;
    private String message;
}
