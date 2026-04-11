package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.Homeless;

import java.time.LocalDate;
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
}
