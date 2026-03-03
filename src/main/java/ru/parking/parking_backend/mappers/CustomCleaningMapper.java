package ru.parking.parking_backend.mappers;

import org.springframework.stereotype.Component;
import ru.parking.parking_backend.dto.ShortCleaningResponse;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CustomCleaningMapper {
    public static List<ShortCleaningResponse> toDto(Map<Integer, LocalDate> map) {
        List<ShortCleaningResponse> result = new ArrayList<>();
        if (map == null) {
            return result;
        }

        for (Map.Entry<Integer, LocalDate> entry : map.entrySet()) {
            ShortCleaningResponse dto = new ShortCleaningResponse();
            dto.setParkingNumber(Math.toIntExact(entry.getKey())); // Long → Integer
            dto.setCleaningDate(entry.getValue());
            result.add(dto);
        }

        return result;
    }
}
