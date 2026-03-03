package ru.parking.parking_backend.job;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.repository.OutboxMessageRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecoveryJobService {

    private final OutboxMessageRepository repository;

    @Scheduled(cron = "0 */10 9-22 * * ?")
    @Transactional
    public void RecoveryInProgress() {
        int updated = repository.resetFreezeInProgress();
        log.debug("Reset {} freeze messages in IN_PROGRESS back to NEW", updated);
    }
}
