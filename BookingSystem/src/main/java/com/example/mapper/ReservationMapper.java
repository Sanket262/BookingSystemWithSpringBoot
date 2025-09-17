
package com.example.mapper;

import com.example.dto.ReservationDto;
import com.example.entity.Reservation;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(target = "resourceId", source = "resource.id")
    @Mapping(target = "userId", source = "user.id")
    ReservationDto toDto(Reservation reservation);

    @Mapping(target = "resource.id", source = "resourceId")
    @Mapping(target = "user.id", source = "userId")
    Reservation toEntity(ReservationDto dto);
}
