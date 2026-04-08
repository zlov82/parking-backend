package ru.parking.parking_backend.dto.plate_recognizer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PlateRecognizerResponse {
    private List<PlateResult> results;
}
