package ru.parking.parking_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PlanCleaningRequest {

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate cleaningDate;

    @Positive
    private Integer startParkingNumber;

    @Positive
    private Integer endParkingNumber;

    private String comment;
}
