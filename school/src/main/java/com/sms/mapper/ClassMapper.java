package com.sms.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.sms.dto.AcademicClassDto;
import com.sms.dto.ClassRequestDto;
import com.sms.entity.AcademicClass;

@Mapper(componentModel = "spring")
public interface ClassMapper {

    ClassMapper MAPPER = Mappers.getMapper(ClassMapper.class);

    AcademicClassDto mapToDto(AcademicClass teacher);

    AcademicClass mapToEntity(AcademicClassDto teacherDto);

    AcademicClass mapToEntity(ClassRequestDto teacherDto);

}
