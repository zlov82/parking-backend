package ru.parking.parking_backend.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class NotifyPlanResponse {

    private Long telegramId;

    private Integer parkingNumber;

    private LocalDate cleaningDate;

    private LocalDateTime notifyAt;

    private Boolean notified = false;


}
