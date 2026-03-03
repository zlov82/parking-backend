package ru.parking.parking_backend.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.entity.OutboxMessage;
import ru.parking.parking_backend.repository.OutboxMessageRepository;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BotMessageSenderService {

    private final OutboxMessageRepository repository;
    private final OutboxMessageProcessor processor;

    public void sendBatch(int batchSize) {
        log.debug("Start send batch");
        List<OutboxMessage> outboxMessages = fetchBatch(batchSize);
        log.debug("count outbox to send: {}", outboxMessages.size());
        for (OutboxMessage message : outboxMessages) {
            processor.processMessage(message); // отдельная транзакция
        }
    }

    @Transactional
    private List<OutboxMessage> fetchBatch(int batchSize) {
        List<UUID> ids = repository.findBatchIds(batchSize);
        if (ids.isEmpty()) {
            log.debug("not found messages to send");
            return List.of();
        }
        repository.markInProgress(ids);
        return repository.findAllById(ids);
    }

}
