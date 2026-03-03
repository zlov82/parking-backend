package ru.parking.parking_backend.mappers;

import org.mapstruct.Mapper;
import ru.parking.parking_backend.dto.CreateUserRequest;
import ru.parking.parking_backend.dto.CreateUserResponse;
import ru.parking.parking_backend.entity.TelegramUser;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TelegrammUserMapper {

    TelegramUser toEntity(CreateUserRequest createUserRequest);
    CreateUserResponse toDto(TelegramUser telegramUser);
    List<CreateUserResponse> toDto(List<TelegramUser> listUsers);

}
