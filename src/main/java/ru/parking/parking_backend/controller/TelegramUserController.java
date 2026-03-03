package ru.parking.parking_backend.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.parking.parking_backend.dto.CreateUserRequest;
import ru.parking.parking_backend.dto.CreateUserResponse;
import ru.parking.parking_backend.entity.TelegramUser;
import ru.parking.parking_backend.mappers.TelegrammUserMapper;
import ru.parking.parking_backend.service.TelegramCleaningService;

import java.util.List;

@RestController
@RequestMapping("/api/user")
@Tag(name = "user-controller", description = "User management")
@SecurityRequirement(name = "ApiKeyAuth") // должно совпадать с OpenAPI config
@RequiredArgsConstructor
public class TelegramUserController {
    private final TelegramCleaningService service;
    private final TelegrammUserMapper mapper;

    @GetMapping("{id}")
    @Operation(summary = "Получить парковочные места пользователя")
    public List<Integer> getUsers(@PathVariable Long id) {
        return service.getParkingsByUserId(id).stream().map(TelegramUser::getParkingNumber).toList();
    }

    @PostMapping
    @Operation(summary = "Привязать парковочное место к пользователю")
    public CreateUserResponse createUser(@Valid @RequestBody CreateUserRequest createUserRequest) {
        return mapper.toDto(service.saveUser(mapper.toEntity(createUserRequest)));
    }

    @DeleteMapping("/{telegramId}/{parkingNumber}")
    @Operation(summary = "Удалить привязку пользователя и парковочного места")
    public void deleteUser(@PathVariable Long telegramId, @PathVariable Integer parkingNumber) {
        service.deleteUserById(telegramId,parkingNumber);
        return;
    }
}
