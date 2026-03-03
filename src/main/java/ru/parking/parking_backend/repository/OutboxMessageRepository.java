package ru.parking.parking_backend.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.OutboxMessage;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {

    /**
     * Заполняет outbox_message для всех пользователей, чьи парковки попадают под уборку на завтра.
     * Создаёт отдельное сообщение на каждое парковочное место.
     */
    @Modifying
    @Transactional
    @Query(
            value = """
                        INSERT INTO outbox_message (
                            created_at,
                            telegram_id,
                            parking_number,
                            message_body,
                            status,
                            next_retry_at,
                            retry_count,
                            cleaning_date
                        )
                        SELECT
                            now() AS created_at,
                            tu.telegram_id AS telegram_id,
                            tu.parking_number AS parking_number,
                            format(
                                'Уборка машиноместа %s запланирована на завтра %s.',
                                tu.parking_number,
                                to_char(cp.cleaning_date, 'DD.MM.YYYY')
                            ) AS message_body,
                            'NEW' AS status,
                            now() AS next_retry_at,
                            0 AS retry_count,
                            cp.cleaning_date AS cleaning_date
                        FROM cleaning_plan cp
                        JOIN telegram_user tu
                            ON tu.parking_number BETWEEN cp.parking_from AND cp.parking_to
                        WHERE cp.cleaning_date = CURRENT_DATE + INTERVAL '1 day'
                        AND NOT EXISTS (
                            SELECT 1
                            FROM outbox_message om
                            WHERE om.telegram_id = tu.telegram_id
                              AND om.parking_number = tu.parking_number
                              AND om.cleaning_date = cp.cleaning_date
                        )
                    """,
            nativeQuery = true
    )
    void populateOutboxForTomorrow();


    @Modifying(clearAutomatically = true)
    @Transactional
    @Query(
            value = """
                    UPDATE outbox_message
                    SET status = 'IN_PROGRESS',
                        updated_at = now()
                    WHERE message_id IN (:ids)
                    """,
            nativeQuery = true
    )
    void markInProgress(List<UUID> ids);

    @Modifying
    @Transactional
    @Query(
            value = """
                            UPDATE outbox_message
                            SET status = :status,
                            error_code = :errorCode,
                            error_message = :errorMessage,
                            updated_at = now(),
                            send_at = CASE
                            WHEN :status = 'SUCCESS' THEN now()
                            ELSE send_at
                        END
                    WHERE message_id = :messageId
                    """,
            nativeQuery = true
    )
    void updateStatus(
            UUID messageId,
            String status,
            String errorCode,
            String errorMessage
    );

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE outbox_message
            SET retry_count = retry_count + 1,
                next_retry_at = :nextRetryAt,
                status = 'NEW',
                updated_at = now(),
                error_code = :errorCode,
                error_message = :errorMessage
            WHERE message_id = :messageId
            """,
            nativeQuery = true
    )
    void retry(
            UUID messageId,
            OffsetDateTime nextRetryAt,
            String errorCode,
            String errorMessage
    );

    @Query(value = """
            SELECT message_id
            FROM outbox_message
            WHERE status = 'NEW'
                AND next_retry_at < now()
            ORDER BY created_at
            LIMIT :batchSize
            """,
            nativeQuery = true)
    List<UUID> findBatchIds(int batchSize);

    @Modifying
    @Query(value = """
                UPDATE outbox_message
                SET status = 'NEW',
                    updated_at = now()
                WHERE status = 'IN_PROGRESS'
                  AND updated_at < now() - interval '10 minutes'
            """, nativeQuery = true)
    int resetFreezeInProgress();

    @Modifying
    @Transactional
    @Query(
            value = """
                        INSERT INTO outbox_message (
                            created_at,
                            telegram_id,
                            message_body,
                            status
                        )
                        VALUES (
                            now(),
                            :chatId,
                            :message,
                            'NEW'
                            )
                    """,
            nativeQuery = true
    )
    void populateOutboxMessage(Long chatId, String message);

}


