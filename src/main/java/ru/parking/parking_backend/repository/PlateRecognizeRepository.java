package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.PlateRecognize;

import java.util.Optional;

@Repository
public interface PlateRecognizeRepository extends JpaRepository<PlateRecognize, Long> {
    public Optional<PlateRecognize> findByFileId(String fileId);
}
