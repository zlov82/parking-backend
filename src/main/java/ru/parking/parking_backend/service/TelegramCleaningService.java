package ru.parking.parking_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.entity.TelegramUser;
import ru.parking.parking_backend.repository.TelegramUserRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TelegramCleaningService {
    private final TelegramUserRepository userRepository;
    private final TelegramUserCleaningService telegramUserCleaningService;

    public TelegramUser saveUser(TelegramUser user) {
        TelegramUser newUser = userRepository.save(user);
        telegramUserCleaningService.buildForTelegramUser(newUser);
        return newUser;
    }

    public List<TelegramUser> getParkingsByUserId(Long telegramId) {
        return userRepository.findAllByTelegramId(telegramId);
    }

    public void deleteUserById(Long telegramId, Integer parkingNumber) {
        Optional<TelegramUser> user = userRepository.findByTelegramIdAndParkingNumber(telegramId, parkingNumber);
        user.ifPresent(userRepository::delete);
        return;
    }

}
