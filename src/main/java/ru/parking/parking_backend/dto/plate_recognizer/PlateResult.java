package ru.parking.parking_backend.dto.plate_recognizer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlateResult {
    private String plate;
}
