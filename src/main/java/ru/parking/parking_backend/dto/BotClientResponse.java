package ru.parking.parking_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BotClientResponse {
    private int httpCode;
    private BotMessageResponse body;
}
