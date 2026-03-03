package ru.parking.parking_backend.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.entity.CleaningFree;
import ru.parking.parking_backend.entity.CleaningPlan;
import ru.parking.parking_backend.repository.CleaningFreeRepository;
import ru.parking.parking_backend.repository.CleaningPlanRepository;
import ru.parking.parking_backend.repository.OutboxMessageRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxJobService {

    private final OutboxMessageRepository outboxRepository;
    private final CleaningPlanRepository cleaningRepository;
    private final CleaningFreeRepository cleaningFreeRepository;

    @Value("${bot.group}")
    private Long chatId;

    @Scheduled(cron = "0 */10 9-22 * * ?")
    //@Scheduled(cron = "0 */1 * * * ?")
    public void prepareTomorrowNotification() {
        log.debug("Start prepareTomorrowNotification");
        outboxRepository.populateOutboxForTomorrow();
    }

    //Сообщение в группу об уборке конкретных машиномест сегодня
    @Scheduled(cron = "0 0 10 * * ?")
    //@Scheduled(cron = "0 */2 * * * ?")
    public void prepareTodayCleaningMessage() {
        log.debug("Start prepareTodayCleaningMessage");
        // проверяем, что в настройках есть групповой чат, куда нужно отправить сообщение
        if (chatId == null) {
            log.warn("Telegram chatId is not configured or invalid: {}", chatId);
            return;
        }

        Optional<CleaningPlan> plan = cleaningRepository.findByCleaningDate(LocalDate.now());
        if (plan.isPresent()) {
            log.info("prepare today cleaning plan to group notify");

            String formattedDate = plan.get().getCleaningDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            String message = String.format(
                    "Напоминаю!\nСегодня %s должна производиться уборка машиномест с %s по %s",
                    formattedDate,
                    plan.get().getParkingFrom(),
                    plan.get().getParkingTo()
            );
            createBroadcastMessage(message);
        } else {
            log.info("Not cleaning plan today");
        }
    }


    //Сообщение о том, что сегодня будут убираться свободные ММ
    @Scheduled(cron = "0 0 10 * * ?")
    //@Scheduled(cron = "0 */2 * * * ?")
    public void prepareTodayFreeCleaningMessage() {
        log.info("Start prepareTodayCleaningMessage");
        if (chatId == null) {
            log.warn("Telegram chatId is not configured or invalid: {}", chatId);
            return;
        }
        Optional<CleaningFree> cleaningFree = cleaningFreeRepository.findByCleaningFreeDate(LocalDate.now());

        if (cleaningFree.isPresent()) {
            log.info("Find today free cleaning plan");
            String formattedDate = cleaningFree.get().getCleaningFreeDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
            String message = String.format(
                    "Напоминаю!\nСегодня %s должна производиться уборка свободных машиномест",
                    formattedDate
            );
            createBroadcastMessage(message);
        } else {
            log.info("Not free cleaning messages");
        }
    }

    private void createBroadcastMessage(String message) {
        try {
            outboxRepository.populateOutboxMessage(chatId, message);
            log.info("Notification queued for chatId {}: {}", chatId, message);
        } catch (Exception e) {
            log.error("Failed to queued message for group {}", chatId, e);
        }
    }
}
