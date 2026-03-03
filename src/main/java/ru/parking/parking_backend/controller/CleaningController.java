package ru.parking.parking_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import ru.parking.parking_backend.config.FoundApiResponse;
import ru.parking.parking_backend.config.NotFoundApiResponse;
import ru.parking.parking_backend.dto.CleaningPlanResponse;
import ru.parking.parking_backend.dto.PlanCleaningRequest;
import ru.parking.parking_backend.mappers.CleaningMapper;
import ru.parking.parking_backend.service.CleaningPlanService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@SecurityRequirement(name = "ApiKeyAuth")
@RequestMapping("/api/v1/cleaning")
@Tag(
        name = "cleaning-controller",
        description = "Уборка парковочных мест"
)
@RequiredArgsConstructor
public class CleaningController {

    private final CleaningPlanService service;
    private final CleaningMapper mapper;

    @GetMapping("/parking/{parkingNumber}")
    @Operation(
            summary = "Дата уборки по номеру машиноместа",
            description = "Дата уборки может быть в прошлом"
    )
    @FoundApiResponse
    @NotFoundApiResponse
    public CleaningPlanResponse getCleaning(@PathVariable Integer parkingNumber) {
        return mapper.toDto(service.getNextCleaningForParking(parkingNumber));
    }

    @GetMapping("/date/{cleaningDate}")
    @Operation(
            summary = "Информация по уборке за дату"
    )
    @FoundApiResponse
    @NotFoundApiResponse
    public CleaningPlanResponse getCleaningByDate(@PathVariable LocalDate cleaningDate) {
        return mapper.toDto(service.getCleaningByDate(cleaningDate));

    }

    @GetMapping("/user/{userId}")
    @Operation(
            summary = "Информация по уборке по машиноместам за пользователем"
    )
    @FoundApiResponse
    @NotFoundApiResponse
    public Map<Integer, List<LocalDate>> getCleaningsByUser(@PathVariable Long userId) {
        Map<Integer, List<LocalDate>> map = service.getCleaningByUser(userId);
        log.debug("Response /api/v1/cleaning/user/{}\n{}", userId, map);
        return map;
    }

    @GetMapping("/next")
    @Operation(
            summary = "Список будущих N уборок"
    )
    public List<CleaningPlanResponse> getNextCleaningPlans(
            @RequestParam(name = "limit", defaultValue = "10") int limit
    ) {
        return mapper.toDto(service.getLastNextCleaningPlans(limit).orElse(null));
    }

    @PostMapping()
    @Operation(
            summary = "Записать план уборки машиномест на дату",
            description = "При повторном вызове с существующей датой - данные будут перезаписаны. " +
                    "Условие: endParkingNumber > startParkingNumber"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Запись создалась/успешно перезаписалась"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входящих параметов"),
    })
    public CleaningPlanResponse createPlanCleaning(@Valid @RequestBody PlanCleaningRequest planCleaningRequest) {
        log.debug("createPlanCleaning: {}", planCleaningRequest);
        return mapper.toDto(service.createCleaningPlan(mapper.toEntity(planCleaningRequest)));
    }

    @DeleteMapping("{dateCleaning}")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = ""),
    })
    public Void deleteCleaningPlan(
            @Parameter(description = "В формате YYYYY-MM-DD", example = "2026-02-01")
            @PathVariable LocalDate dateCleaning) {
        service.deletePlanByDate(dateCleaning);
        return null;
    }

}
