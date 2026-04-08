package ru.parking.parking_backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.parking.parking_backend.config.FoundApiResponse;
import ru.parking.parking_backend.config.NotFoundApiResponse;
import ru.parking.parking_backend.entity.CleaningFree;
import ru.parking.parking_backend.service.CleaningFreeService;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/cleaning/free")
@RequiredArgsConstructor
public class CleaningFreeController {

    private final CleaningFreeService service;

    @PostMapping
    @FoundApiResponse
    @NotFoundApiResponse
    public LocalDate saveCleaningFree(@Valid @RequestParam LocalDate date) {
        log.debug("Receive POST /api/v1/cleaning/free with date = {}",date);
        return service.saveCleaningFree(date);
    }

    @DeleteMapping
    public void deleteCleaningFree(@Valid @RequestParam LocalDate date) {
        service.deleteCleaningFree(date);
    }

    @GetMapping("/next")
    private List<LocalDate> getNextFreeCleaning() {
        log.debug("Receive GET /api/v1/cleaning/free");
        return service.getNext30daysFreeCleaning().stream()
                .map(CleaningFree::getCleaningFreeDate)
                .toList();
    }

}
