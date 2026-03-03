package ru.parking.parking_backend.config;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD}) // указываем, что аннотация применяется к методам
@Retention(RetentionPolicy.RUNTIME) // аннотация видна во время выполнения (для Swagger)
@ApiResponse(
        responseCode = "404",
        description = "Объект не найден",
        content = @Content(schema = @Schema(implementation = ru.parking.parking_backend.exception.ErrorResponse.class))
)
public @interface NotFoundApiResponse {
}