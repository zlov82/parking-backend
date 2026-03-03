package ru.parking.parking_backend.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.client.BotClient;
import ru.parking.parking_backend.dto.BotClientResponse;
import ru.parking.parking_backend.entity.OutboxMessage;
import ru.parking.parking_backend.entity.OutboxStatuses;
import ru.parking.parking_backend.repository.OutboxMessageRepository;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxMessageProcessor {

    private final BotClient bot;
    private final OutboxMessageRepository repository;

    @Value("${outbox.retry.max-count}")
    private int maxRetryCount;

    @Transactional
    public void processMessage(OutboxMessage message) {
        try {
            log.info("Message to {} {}", message.getTelegramId(), message.getMessageBody());

            BotClientResponse response = bot.sendMessageToTelegramUser(
                    message.getTelegramId(),
                    message.getMessageBody()
            );
            handleResponse(message, response);

        } catch (Exception e) {
            log.error("Error while sending message {}: {}", message.getMessageId(), e.getMessage());
            repository.retry(message.getMessageId(), OffsetDateTime.now().plusMinutes(10),
                    null,
                    "something wrong");
        }
    }

    private void handleResponse(OutboxMessage message, BotClientResponse response) {
        String code = response.getBody() != null && response.getBody().getCode() != null
                ? response.getBody().getCode().toString()
                : null;

        String msg = response.getBody() != null
                ? response.getBody().getMessage()
                : null;

        log.debug("Send message status {}", response.getHttpCode());

        if (response.getHttpCode() == 200) {
            repository.updateStatus(message.getMessageId(), OutboxStatuses.SUCCESS, code, null);

        } else if (response.getHttpCode() == 421) { // пользователь заблокировал бота
            log.warn("User {} blocked bot", message.getTelegramId());
            repository.updateStatus(message.getMessageId(), OutboxStatuses.FAILED, code, msg);
        } else {
            // retry логика с учётом maxRetry
            if (message.getRetryCount() + 1 >= maxRetryCount) {
                log.warn("Max send retries exceeded for message {}", message.getMessageId());
                repository.updateStatus(message.getMessageId(), OutboxStatuses.FAILED, null,
                        "max retry count has been exceeded");
            } else {
                repository.retry(message.getMessageId(), OffsetDateTime.now().plusMinutes(10), code, msg);
            }
        }
    }
}
