package ru.parking.parking_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.parking.parking_backend.entity.TelegramUser;

import java.util.List;
import java.util.Optional;

@Repository
public interface TelegramUserRepository extends JpaRepository<TelegramUser, Long> {
    List<TelegramUser> findAllByTelegramId(Long telegramId);

    Optional<TelegramUser> findByTelegramIdAndParkingNumber(
            Long telegramId,
            Integer parkingNumber
    );

    List<TelegramUser> findByParkingNumberBetween(Integer from, Integer to);

}
