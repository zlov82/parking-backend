package ru.parking.parking_backend.config;

import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD}) // указываем, что аннотация применяется к методам
@Retention(RetentionPolicy.RUNTIME) // аннотация видна во время выполнения (для Swagger)
@ApiResponse(
        responseCode = "200",
        description = "Объект найден")
public @interface FoundApiResponse {
}
