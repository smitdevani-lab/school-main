package com.sms.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sms.dto.TeacherDto;
import com.sms.dto.TeacherRequestDto;

public interface ITeacherService {
    
    TeacherDto createTeacher(TeacherRequestDto teacherRequestDto);

    TeacherDto getTeacherById(Long id);

    Page<TeacherDto> getAllTeachers(Pageable pageable);

    TeacherDto updateTeacher(Long id, TeacherRequestDto teacherRequestDto);

    void deleteTeacher(Long id);

}
