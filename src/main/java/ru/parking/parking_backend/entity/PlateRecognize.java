package ru.parking.parking_backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ru.parking.parking_backend.mappers.StringListConverter;

import java.util.List;

@Entity
@Table(name = "plate_recognize")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlateRecognize {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "telegram_file_id", nullable = false, columnDefinition = "TEXT")
    private String fileId;

    @Column(name = "recognize_answer", nullable = false, columnDefinition = "TEXT")
    @Convert(converter = StringListConverter.class)
    private List<String> answer;

}
