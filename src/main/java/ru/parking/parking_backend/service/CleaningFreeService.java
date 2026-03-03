package ru.parking.parking_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.entity.CleaningFree;
import ru.parking.parking_backend.exception.ResourceNotFoundException;
import ru.parking.parking_backend.repository.CleaningFreeRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CleaningFreeService {
    private final CleaningFreeRepository repository;

    public LocalDate saveCleaningFree(LocalDate date) {
        Optional<CleaningFree> savedCleaning = repository.findByCleaningFreeDate(date);
        savedCleaning.ifPresent(repository::delete);

        CleaningFree cleaningFree = new CleaningFree();
        cleaningFree.setCleaningFreeDate(date);
        return repository.save(cleaningFree).getCleaningFreeDate();
    }

    public void deleteCleaningFree(LocalDate date) {
        Optional<CleaningFree> cleaning = repository.findByCleaningFreeDate(date);
        cleaning.ifPresent(repository::delete);
    }

    public List<CleaningFree> getNext30daysFreeCleaning() {
        LocalDate start = LocalDate.now();
        LocalDate end = start.plusDays(30);
        List<CleaningFree> cleaningFrees = repository.findAllByCleaningFreeDateBetween(start, end);

        if (cleaningFrees.isEmpty()) {
            throw new ResourceNotFoundException("No free cleanings on dates " + start + " - " + end);
        }

        return cleaningFrees;
    }
}
