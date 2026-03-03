package ru.parking.parking_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.parking.parking_backend.entity.CleaningPlan;
import ru.parking.parking_backend.entity.TelegramUser;
import ru.parking.parking_backend.exception.ResourceNotFoundException;
import ru.parking.parking_backend.repository.CleaningPlanRepository;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class CleaningPlanService {
    private final CleaningPlanRepository repository;
    private final TelegramUserCleaningService notifyBuilder;
    private final TelegramCleaningService userService;

    public CleaningPlan createCleaningPlan(CleaningPlan cleaningPlan) {
        Optional<CleaningPlan> oldCleaning = repository.findByCleaningDate(cleaningPlan.getCleaningDate());
        oldCleaning.ifPresent(repository::delete);
        CleaningPlan newplan = repository.save(cleaningPlan);
        notifyBuilder.buildForCleaningPlan(newplan);
        return newplan;
    }

    public CleaningPlan getNextCleaningForParking(Integer parkingNumber) {
        Optional<CleaningPlan> futurePlan = repository.findNextCleaningForParking(LocalDate.now(), parkingNumber);
        if (futurePlan.isPresent()) {
            return futurePlan.get();
        }
        return repository.findLastCleaningForParking(parkingNumber).orElseThrow(() -> new ResourceNotFoundException(
                        "Cleaning plan not found for parking place " + parkingNumber
        ));
    }

    public List<CleaningPlan> getNextCleaningPlansByParking(Integer parking) {
        return repository.findNextCleaningsForParking(LocalDate.now(),parking)
                .orElseThrow(() ->new ResourceNotFoundException("Cleaning plan not found for parking place" + parking));
    }

    public CleaningPlan getCleaningByDate(LocalDate requestDate) {
        return repository.findByCleaningDate(requestDate).orElseThrow(
                () -> new ResourceNotFoundException(
                        "Cleaning plan not found at " + requestDate
                )
        );
    }

    public Optional<List<CleaningPlan>> getLastNextCleaningPlans(Integer count) {
        return repository.findNextCleanings(count);
    }

    public boolean deletePlanByDate(LocalDate requestDate) {
        Optional<CleaningPlan> oldPlan = repository.findByCleaningDate(requestDate);
        if (oldPlan.isPresent()) {
            repository.delete(oldPlan.get());
            return true;
        }
        return false;
    }

    public Map<Integer,List<LocalDate>> getCleaningByUser(Long userId) {
        //найти все парковочные места клиента
        List<Integer> parkingList = userService.getParkingsByUserId(userId).stream()
                .map(TelegramUser::getParkingNumber)
                .toList();

        HashMap<Integer, List<LocalDate>> cleanings = new HashMap<>();

        // для каждого парковочного места заполняем даты уборок
        for (Integer parkingNumber : parkingList) {
            Optional<List<CleaningPlan>> plan = repository.findNextCleaningsForParking(LocalDate.now(), parkingNumber);

            if (plan.isPresent()) {
                List<CleaningPlan> cleaningPlan = plan.get();

                List<LocalDate> cleaningDates = new ArrayList<>();
                for (CleaningPlan p : cleaningPlan) {
                    cleaningDates.add(p.getCleaningDate());
                }
                cleanings.put(parkingNumber,cleaningDates);
            }
        }

        //убираем из мапы все key у которыйх список дат уборок пустой
        cleanings.entrySet().removeIf(entry ->
                entry.getValue() == null || entry.getValue().isEmpty()
        );
        if (cleanings.isEmpty()) {
            throw new ResourceNotFoundException("нет запланированных уборок для пользователя");
        }

        return cleanings;

    }

}
