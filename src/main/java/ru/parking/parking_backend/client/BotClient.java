package ru.parking.parking_backend.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import ru.parking.parking_backend.dto.BotClientResponse;
import ru.parking.parking_backend.dto.BotMessageResponse;

@Slf4j
@Service
@RequiredArgsConstructor
public class BotClient {
    private final WebClient telegramBotClient;

    public BotClientResponse sendMessageToTelegramUser(Long chatId, String message) {
        try {
            ResponseEntity<BotMessageResponse> response = telegramBotClient.post()
                    .uri("/message/send")
                    .bodyValue(new CreateBotSendMessageRequest(
                            chatId,
                            message
                    ))
                    .exchangeToMono(clientResponse ->
                            clientResponse.toEntity(BotMessageResponse.class)
                    )
                    .block();


            if (response == null) {
                return new BotClientResponse(500, null);
            }

            return new BotClientResponse(
                    response.getStatusCode().value(),
                    response.getBody()
            );
        } catch (Exception e) {
            log.warn("Problems with send message to bot {}", e.getMessage());
            return new BotClientResponse(500, null);
        }
    }

    // DTO
    private record CreateBotSendMessageRequest(
            Long chatId,
            String message
    ) {
    }


}
