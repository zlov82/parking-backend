package ru.parking.parking_backend.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.parking.parking_backend.dto.homeless.StatisticsPeriod;
import ru.parking.parking_backend.entity.Homeless;
import ru.parking.parking_backend.entity.PlateRecognize;
import ru.parking.parking_backend.service.HomelessService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/homeless")
@RequiredArgsConstructor
public class HomelessController {

    private final HomelessService service;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadPhoto(
            @RequestParam("telegramFileId") String telegramFileId,
            @RequestParam("userId") Long userId,
            @RequestParam("chatId") Long chatId,
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        log.debug("Receive homeless photo from {}",userId);
        Homeless homeless = new Homeless();
        homeless.setTelegramFileId(telegramFileId);
        homeless.setUserId(userId);
        homeless.setChatId(chatId);
        homeless.setMimeType(file.getContentType());
        homeless.setImage(file.getBytes());

        List<String> plates = service.saveAndRecognize(homeless);
        log.debug("Body to response: {}",plates);

        return ResponseEntity.ok().body(plates);
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<?> getInfoByFileId(@PathVariable String fileId) {
        return ResponseEntity.ok(service.getInfo(fileId));
    }

    @GetMapping("/image/{guid}")
    public ResponseEntity<byte[]> getImage(
            @PathVariable UUID guid,
            @RequestParam(defaultValue = "false") boolean download
    ) {
        return service.getImageByGuid(guid)
                .map(img -> ResponseEntity.ok()
                        .contentType(img.mimeType() != null
                                ? MediaType.parseMediaType(img.mimeType())
                                : MediaType.APPLICATION_OCTET_STREAM)
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                (download ? "attachment" : "inline") + "; filename=\"" + guid + "\"")
                        .body(img.data())
                )
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{fileId}/{plateNumber}")
    public ResponseEntity<?> updateHomeless(
            @PathVariable String fileId,
            @PathVariable String plateNumber,
            @RequestParam (name = "auto", defaultValue = "true") boolean auto
    ) {
        if (service.setPlate(fileId,plateNumber, auto)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    @GetMapping("/exists/{plateNumber}")
    public ResponseEntity<?> isPlateNumber(
            @PathVariable String plateNumber,
            @RequestParam(name = "date", required = false) LocalDate date
    ) {
        LocalDate searchDate = date != null ? date : LocalDate.now();
        Boolean isAlreadyExist = service.alreadyExists(plateNumber, searchDate);
        if (isAlreadyExist) {
            return ResponseEntity.ok(Map.of("date", searchDate));
        }
        return ResponseEntity.status(404).body(Map.of("date", searchDate));
    }

    @GetMapping("/statistics")
    public ResponseEntity<?> getStatistics(
            @RequestParam(defaultValue = "MONTH") StatisticsPeriod period
    ) {
        return ResponseEntity.ok(service.getStatistics(period));
    }

}
