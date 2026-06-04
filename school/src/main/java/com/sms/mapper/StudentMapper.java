package com.sms.mapper;

import java.util.ArrayList;
import java.util.List;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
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

    @Named("listToMapStudent")
    default List<StudentDto> listToMapStudent(List<Student> students) {
        List<StudentDto> studentDtoSet = new ArrayList<>();
        students.forEach(e -> {
            studentDtoSet.add(mapToDto(e));
        });
        return studentDtoSet;
    }

}