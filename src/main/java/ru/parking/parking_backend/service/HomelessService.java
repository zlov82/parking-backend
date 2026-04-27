package ru.parking.parking_backend.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.client.RecognitionClient;
import ru.parking.parking_backend.entity.Homeless;
import ru.parking.parking_backend.entity.PlateRecognize;
import ru.parking.parking_backend.exception.ResourceNotFoundException;
import ru.parking.parking_backend.repository.HomelessRepository;
import ru.parking.parking_backend.repository.PlateRecognizeRepository;

import ru.parking.parking_backend.dto.homeless.HomelessStatisticsResponse;
import ru.parking.parking_backend.dto.homeless.StatisticsPeriod;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class HomelessService {

    private final HomelessRepository repository;
    private final JdbcTemplate jdbcTemplate;
    private final RecognitionClient plateRecognize;
    private final PlateRecognizeRepository plateRecognizeRepository;

    @Value("${plate.images-host}")
    String imagesHost;

    public List<String> saveAndRecognize(Homeless homeless) {
        log.info("Received a homeless image  save {}",homeless.getTelegramFileId());

        String fileId = homeless.getTelegramFileId();
        int savedFiles = repository.countImagesByFileId(fileId);
        if (savedFiles > 0) {
            log.info("There are already files in the repository");
            Optional<PlateRecognize> r =  plateRecognizeRepository.findByFileId(fileId);
            log.info("r = {}",r.get().getId());
            log.info("bd plates answer {}", r.get().getAnswer());
            return r.get().getAnswer();
        }

        UUID imageGuid = repository.insertAndReturnGuid(
                homeless.getTelegramFileId(),
                homeless.getUserId(),
                homeless.getChatId(),
                homeless.getMimeType(),
                homeless.getImage()
        );

        if (imageGuid == null) {
            log.info("Image save FAIL");
            return List.of();
        }

        log.info("Image SUCCESSED saved. GUID {}",imageGuid);
        return plateRecognize(imageGuid, fileId);
        //todo если вернулся один номер - проверить, не загружали ли в сегодняшнем числе
        //другой файл с таким же номером, если загружали - отдать негативный код ответа
    }

    public Optional<ImageData> getImageByGuid(UUID guid) {
        String sql = "SELECT image, mime_type FROM homeless WHERE guid = ?";

        return jdbcTemplate.query(sql, new Object[]{guid}, rs -> {
            if (rs.next()) {
                byte[] image = rs.getBytes("image");       // <- правильно для bytea
                String mimeType = rs.getString("mime_type");
                return Optional.of(new ImageData(image, mimeType));
            }
            return Optional.empty();
        });
    }

    @Transactional
    public boolean setPlate(String fileId, String number, Boolean isAuto) {
        log.debug("Update homeless fieldId {}, number {}", fileId, number);
        int updated = repository.updatePlateNumber(fileId,number, isAuto);
        return updated > 0;
    }

    @Transactional
    public boolean setPlate(UUID guid, String number) {
        log.debug("Update homeless guid {}, number {}", guid, number);
        int updated = repository.updatePlateNumber(guid,number);
        return updated > 0;
    }

    private List<String> plateRecognize(UUID uuid, String fileId) {

        StringBuilder imageUrl = new StringBuilder(imagesHost)
                .append("/homeless/image/")
                .append(uuid);

        log.debug("Image url for recognize {}", imageUrl);
        Optional<List<String>> optional = plateRecognize.recognizePlate(imageUrl.toString());

        if (optional.isPresent()) {
            List<String> answer = optional.get();
            PlateRecognize r = new PlateRecognize();
            r.setFileId(fileId);
            r.setAnswer(answer);
            plateRecognizeRepository.save(r);
        }
        return optional.orElseGet(List::of);
    }

    public PlateNumber getInfo(String fileId) {
        String plate = repository.FindByFileId(fileId);
        if (plate == null) {
            throw new ResourceNotFoundException("Not found image fileId " + fileId);
        }
        return new PlateNumber(plate);
    }

    public Boolean alreadyExists(String number, LocalDate date) {
        List<Object[]> results = repository.findByPlateNumberOnDate(number, date);
        return !results.isEmpty();
    }

    public HomelessStatisticsResponse getStatistics(StatisticsPeriod period) {
        LocalDateTime from = switch (period) {
            case DAY -> LocalDateTime.now().minusDays(1);
            case WEEK -> LocalDateTime.now().minusWeeks(1);
            case MONTH -> LocalDateTime.now().minusMonths(1);
        };

        long count = repository.countSince(from);
        long uniquePlates = repository.countUniquePlatesSince(from);

        List<HomelessStatisticsResponse.DailyCount> dailyUploads = repository.countByDaySince(from).stream()
                .map(row -> {
                    LocalDate date = row[0] instanceof java.sql.Date sqlDate
                            ? sqlDate.toLocalDate()
                            : (LocalDate) row[0];
                    return HomelessStatisticsResponse.DailyCount.builder()
                            .date(date)
                            .count(((Number) row[1]).longValue())
                            .build();
                })
                .toList();

        List<HomelessStatisticsResponse.PlateFrequency> topPlates = repository.findTopPlatesWithImageSince(from, 10).stream()
                .map(row -> {
                    String guid = (String) row[2];
                    String imageUrl = guid != null ? imagesHost + "/homeless/image/" + guid : null;
                    return HomelessStatisticsResponse.PlateFrequency.builder()
                            .plateNumber((String) row[0])
                            .count(((Number) row[1]).longValue())
                            .imageUrl(imageUrl)
                            .build();
                })
                .toList();

        return HomelessStatisticsResponse.builder()
                .period(period)
                .periodText(period.getText())
                .count(count)
                .uniquePlates(uniquePlates)
                .dailyUploads(dailyUploads)
                .topPlates(topPlates)
                .build();
    }

    public record ImageData(byte[] data, String mimeType) {
    }

    public record PlateNumber(String plateNumber) {}

}
