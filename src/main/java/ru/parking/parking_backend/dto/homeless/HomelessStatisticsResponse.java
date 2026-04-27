package ru.parking.parking_backend.dto.homeless;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class HomelessStatisticsResponse {
    private StatisticsPeriod period;
    private String periodText;
    private long count;
    private long uniquePlates;
    private List<DailyCount> dailyUploads;
    private List<PlateFrequency> topPlates;

    @Data
    @Builder
    public static class DailyCount {
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate date;
        private long count;
    }

    @Data
    @Builder
    public static class PlateFrequency {
        private String plateNumber;
        private long count;
        private String imageUrl;
    }
}
