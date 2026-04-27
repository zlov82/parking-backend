package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.Homeless;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface HomelessRepository extends JpaRepository<Homeless, UUID> {

    @Query(value = "INSERT INTO homeless " +
            "(telegram_file_id, user_id, chat_id, mime_type, image) " +
            "VALUES (:telegramFileId, :userId, :chatId, :mimeType, :image) " +
            "RETURNING guid",
            nativeQuery = true)
    UUID insertAndReturnGuid(
            @Param("telegramFileId") String telegramFileId,
            @Param("userId") Long userId,
            @Param("chatId") Long chatId,
            @Param("mimeType") String mimeType,
            @Param("image") byte[] image
    );

    @Query(value = """
    SELECT image, mime_type 
    FROM homeless WHERE guid = :guid
    """, nativeQuery = true)
    Object[] findImageByGuid(@Param("guid") UUID guid);

    @Query(value = """
    SELECT count(*) 
    FROM homeless 
    WHERE telegram_file_id = :fileId
    """, nativeQuery = true)
    int countImagesByFileId(String fileId);

    @Modifying
    @Query(value = """
    UPDATE homeless
    SET plate_number = :plateNumber, plate_parsed_auto = :isAuto
    WHERE telegram_file_id = :fileId
    """, nativeQuery = true)
    int updatePlateNumber(String fileId, String plateNumber, Boolean isAuto);

    @Modifying
    @Query(value = """
    UPDATE homeless
    SET plate_number = :plateNumber
    WHERE guid = :guid
    """, nativeQuery = true)
    int updatePlateNumber(UUID guid, String plateNumber);

    @Query(value = """
    SELECT plate_number
    FROM homeless
    WHERE telegram_file_id = :fileId
    """, nativeQuery = true)
    String FindByFileId(String fileId);

    @Query(value = """
    SELECT *
    FROM homeless
    WHERE plate_number = :plateNumber
      AND DATE(created_at) = :searchDate
    """, nativeQuery = true)
    List<Object[]> findByPlateNumberOnDate(@Param("plateNumber") String plateNumber, @Param("searchDate") LocalDate searchDate);

    @Query(value = """
    SELECT COUNT(*) FROM homeless
    WHERE created_at >= :from
    and plate_number is not null
    """, nativeQuery = true)
    long countSince(@Param("from") LocalDateTime from);

    @Query(value = """
    SELECT COUNT(DISTINCT plate_number) FROM homeless
    WHERE created_at >= :from AND plate_number IS NOT NULL
    """, nativeQuery = true)
    long countUniquePlatesSince(@Param("from") LocalDateTime from);

    @Query(value = """
    SELECT DATE(created_at) AS date, COUNT(*) AS count
    FROM homeless
    WHERE created_at >= :from
    and plate_number is not null
    GROUP BY DATE(created_at)
    ORDER BY DATE(created_at)
    """, nativeQuery = true)
    List<Object[]> countByDaySince(@Param("from") LocalDateTime from);

    @Query(value = """
    SELECT plate_number, COUNT(*) AS count
    FROM homeless
    WHERE created_at >= :from AND plate_number IS NOT NULL
    GROUP BY plate_number
    ORDER BY count DESC
    LIMIT :limit
    """, nativeQuery = true)
    List<Object[]> findTopPlatesSince(@Param("from") LocalDateTime from, @Param("limit") int limit);

    @Query(value = """
    SELECT plate_number, COUNT(*) AS count,
           CAST((SELECT guid FROM homeless h2
                 WHERE h2.plate_number = h1.plate_number
                   AND h2.created_at >= :from
                   AND h2.plate_number IS NOT NULL
                 ORDER BY h2.created_at DESC LIMIT 1) AS TEXT) AS latest_guid
    FROM homeless h1
    WHERE created_at >= :from AND plate_number IS NOT NULL
    GROUP BY plate_number
    ORDER BY count DESC
    LIMIT :limit
    """, nativeQuery = true)
    List<Object[]> findTopPlatesWithImageSince(@Param("from") LocalDateTime from, @Param("limit") int limit);
}
