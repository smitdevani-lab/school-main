package com.sms.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import com.sms.dto.TeacherDto;
import com.sms.dto.TeacherRequestDto;
import com.sms.entity.Teacher;

@Mapper(componentModel = "spring")
public interface TeacherMapper {

    TeacherMapper MAPPER = Mappers.getMapper(TeacherMapper.class);

    TeacherDto mapToDto(Teacher teacher);

    Teacher mapToEntity(TeacherDto teacherDto);

    @Mapping(target = "school", ignore = true)
    Teacher mapToEntity(TeacherRequestDto teacherDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "school", ignore = true)
    @Mapping(target = "id", ignore = true)
    void updateTeacher(TeacherRequestDto dto, @MappingTarget Teacher teacher);
    
}