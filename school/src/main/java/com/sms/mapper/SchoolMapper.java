package com.sms.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import com.sms.dto.SchoolDto;
import com.sms.entity.School;


@Mapper(componentModel = "spring")
public interface SchoolMapper {

    SchoolDto mapToDto(School school);

    School mapToEntity(SchoolDto schoolDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void updateSchool(SchoolDto dto, @MappingTarget School school);
    
}