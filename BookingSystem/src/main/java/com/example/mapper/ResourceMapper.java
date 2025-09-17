package com.example.mapper;

import com.example.dto.ResourceDto;
import com.example.entity.Resource;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ResourceMapper {
    ResourceDto toDto(Resource resource);
    Resource toEntity(ResourceDto dto);
}