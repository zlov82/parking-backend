package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.CleaningPlan;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CleaningPlanRepository extends JpaRepository<CleaningPlan, Long> {

    @Query("""
            SELECT c FROM CleaningPlan c
            WHERE 1=1
            AND c.cleaningDate >= :today
            AND :parkingNumber BETWEEN c.parkingFrom AND c.parkingTo
            ORDER BY c.cleaningDate ASC
            LIMIT 1
            """)
    Optional<CleaningPlan> findNextCleaningForParking(@Param("today") LocalDate today,
                                                      @Param("parkingNumber") Integer parkingNumber);

    @Query("""
            SELECT c FROM CleaningPlan c
            WHERE 1=1
            AND c.cleaningDate >= :today
            AND :parkingNumber BETWEEN c.parkingFrom AND c.parkingTo
            ORDER BY c.cleaningDate ASC
            """)
    Optional<List<CleaningPlan>> findNextCleaningsForParking(@Param("today") LocalDate today,
                                                             @Param("parkingNumber") Integer parkingNumber);


    @Query("""
            SELECT c FROM CleaningPlan c
            WHERE 1=1
            AND :parkingNumber BETWEEN c.parkingFrom AND c.parkingTo
            ORDER BY c.cleaningDate DESC
            LIMIT 1
            """)
    Optional<CleaningPlan> findLastCleaningForParking(@Param("parkingNumber") Integer parkingNumber);


    @Query("""
            select c FROM CleaningPlan c
            WHERE 1=1
            AND c.cleaningDate >= CURRENT_DATE
            ORDER BY c.cleaningDate ASC
            LIMIT :limit
            """)
    Optional<List<CleaningPlan>> findNextCleanings(@Param("limit") int limit);

    Optional<CleaningPlan> findByCleaningDate(LocalDate cleaningDate);

    List<CleaningPlan> findByCleaningDateAfter(LocalDate date);

}
