
package com.example.mapper;

import com.example.dto.AppUserDto;
import com.example.entity.AppUser;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AppUserMapper {
    AppUserDto toDto(AppUser user);
}
