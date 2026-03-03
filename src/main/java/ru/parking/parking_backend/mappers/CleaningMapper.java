package ru.parking.parking_backend.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import ru.parking.parking_backend.dto.CleaningPlanResponse;
import ru.parking.parking_backend.dto.PlanCleaningRequest;
import ru.parking.parking_backend.dto.ShortCleaningResponse;
import ru.parking.parking_backend.entity.CleaningPlan;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring")
public interface CleaningMapper {

    @Mapping(source = "startParkingNumber", target = "parkingFrom")
    @Mapping(source = "endParkingNumber", target = "parkingTo")
    CleaningPlan toEntity(PlanCleaningRequest request);

    @Mapping(source = "parkingFrom", target = "startParkingNumber")
    @Mapping(source = "parkingTo", target = "endParkingNumber")
    CleaningPlanResponse toDto(CleaningPlan cleaningPlan);

    @Mapping(source = "parkingFrom", target = "startParkingNumber")
    @Mapping(source = "parkingTo", target = "endParkingNumber")
    List<CleaningPlanResponse> toDto(List<CleaningPlan> cleaningList);

}
