package ru.parking.parking_backend.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CleaningPlanResponse {
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate cleaningDate;

    @Positive
    private Integer startParkingNumber;

    @Positive
    private Integer endParkingNumber;

    private String comment;
}
