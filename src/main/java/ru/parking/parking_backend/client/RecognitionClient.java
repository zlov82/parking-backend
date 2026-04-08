package ru.parking.parking_backend.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import ru.parking.parking_backend.dto.plate_recognizer.PlateRecognizerResponse;
import ru.parking.parking_backend.dto.plate_recognizer.PlateResult;
import ru.parking.parking_backend.exception.PlateRecognizedException;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
public class RecognitionClient {

    private final WebClient client;

    public RecognitionClient(
            @Qualifier("PlateClient")
            WebClient webClient
    ) {
        this.client = webClient;
    }

    public Optional<List<String>> recognizePlate(String imageUrl) {

        PlateRecognizerResponse response =
                client.post()
                        .uri("/v1/plate-reader/")
                        .contentType(MediaType.MULTIPART_FORM_DATA)
                        .body(BodyInserters.fromMultipartData("upload_url", imageUrl))
                        .retrieve()
                        .onStatus(
                                HttpStatusCode::is4xxClientError,
                                resp -> resp.bodyToMono(String.class)
                                        .map(body -> new PlateRecognizedException(
                                                "PlateRecognizer client error: " + body))
                        )
                        .onStatus(
                                HttpStatusCode::is5xxServerError,
                                resp -> resp.bodyToMono(String.class)
                                        .map(body -> new PlateRecognizedException(
                                                "PlateRecognizer server error: " + body))
                        )
                        .bodyToMono(PlateRecognizerResponse.class)
                        .doOnNext(r -> log.info("plate recognize received response: {}", r))
                        .block();

        if (response == null || response.getResults() == null) {
            return Optional.empty();
        }

        List<String> places = response.getResults()
                .stream()
                .map(PlateResult::getPlate)
                .filter(Objects::nonNull)
                .map(String::toUpperCase)
                .toList();

        if (places.isEmpty()) {return Optional.empty();}
        return Optional.of(places);
    }

}
