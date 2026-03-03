package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.CleaningFree;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CleaningFreeRepository extends JpaRepository<CleaningFree, Long> {

    Optional<CleaningFree> findByCleaningFreeDate(LocalDate cleaningFreeDate);

    List<CleaningFree> findAllByCleaningFreeDateBetween(LocalDate start, LocalDate end);
}
