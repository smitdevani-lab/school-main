package com.sms.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.entity.Student;


@Mapper(componentModel = "spring")
public interface StudentMapper {

    StudentDto mapToDto(Student student);

    Student mapToEntity(StudentDto studentDto);

    Student mapToEntity(StudentRequestDto requestDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateStudent(StudentRequestDto dto, @MappingTarget Student student);
    
}