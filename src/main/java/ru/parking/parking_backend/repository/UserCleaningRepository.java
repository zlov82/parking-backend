package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.parking.parking_backend.entity.CleaningPlan;
import ru.parking.parking_backend.entity.TelegramUserCleaning;
import ru.parking.parking_backend.entity.TelegramUser;

public interface UserCleaningRepository extends JpaRepository<TelegramUserCleaning, Long> {


    boolean existsByTelegramUserAndCleaningPlan(TelegramUser user, CleaningPlan plan);


}
