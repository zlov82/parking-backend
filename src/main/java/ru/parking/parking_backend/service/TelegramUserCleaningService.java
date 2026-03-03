package ru.parking.parking_backend.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.entity.CleaningPlan;
import ru.parking.parking_backend.entity.TelegramUserCleaning;
import ru.parking.parking_backend.entity.TelegramUser;
import ru.parking.parking_backend.repository.CleaningPlanRepository;
import ru.parking.parking_backend.repository.UserCleaningRepository;
import ru.parking.parking_backend.repository.TelegramUserRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramUserCleaningService {
    private final UserCleaningRepository userCleaningRepository;
    private final TelegramUserRepository userRepository;
    private final CleaningPlanRepository cleaningRepository;

    @Transactional
    public void buildForCleaningPlan(CleaningPlan cleaningPlan) {
        //Текущие пользаки, которых затронет уборка:
        List<TelegramUser> users = userRepository.findByParkingNumberBetween(cleaningPlan.getParkingFrom(),cleaningPlan.getParkingTo());

        for (TelegramUser user : users) {
            boolean exist = userCleaningRepository.existsByTelegramUserAndCleaningPlan(user, cleaningPlan);
            if (!exist) {
                TelegramUserCleaning userCleaning = new TelegramUserCleaning();
                userCleaning.setTelegramUser(user);
                userCleaning.setCleaningPlan(cleaningPlan);
                userCleaning.setTelegramId(user.getTelegramId());
                userCleaning.setParkingNumber(user.getParkingNumber());
                userCleaning.setCleaningDate(cleaningPlan.getCleaningDate());

                userCleaningRepository.save(userCleaning);
            }
        }
    }

    @Transactional
    public void buildForTelegramUser(TelegramUser telegramUser) {
        //найти будушие планы уборки
        List<CleaningPlan> futurePlans = cleaningRepository.findByCleaningDateAfter(LocalDate.now());

        for (CleaningPlan plan : futurePlans) {
            if (telegramUser.getParkingNumber() < plan.getParkingFrom() || telegramUser.getParkingNumber() > plan.getParkingTo()) {
                continue;
            }

            boolean exist = userCleaningRepository.existsByTelegramUserAndCleaningPlan(telegramUser,plan);
            if (exist) continue;

            TelegramUserCleaning userCleaning = new TelegramUserCleaning();
            userCleaning.setTelegramUser(telegramUser);
            userCleaning.setCleaningPlan(plan);
            userCleaning.setTelegramId(telegramUser.getTelegramId());
            userCleaning.setParkingNumber(telegramUser.getParkingNumber());
            userCleaning.setCleaningDate(plan.getCleaningDate());

            userCleaningRepository.save(userCleaning);
        }

    }


    @Transactional
    public void rebuildAll() {
        userCleaningRepository.deleteAll();
        List<TelegramUser> users = userRepository.findAll();
        for (TelegramUser user : users) {
            buildForTelegramUser(user);
        }
    }

    public List<TelegramUserCleaning> getPlan() {
        return userCleaningRepository.findAll();
    }
}
