package ru.parking.parking_backend.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.service.BotMessageSenderService;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxMessageSenderJob {
    private final BotMessageSenderService sender;

    @Value("${outbox.batch-size}")
    private int batchSize;

    @Scheduled(cron = "0 */15 9-22 * * ?")
    //@Scheduled(cron = "0 */1 * * * ?")
    public void SendingNotifications() {
        log.info("Start OutboxMessageSenderJob");
        sender.sendBatch(batchSize);
    }
}
