package com.sms.service;

import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.data.domain.Page;

import com.sms.dto.StudentDetail;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;

public interface IStudentService {

    StudentDto createStudent(StudentRequestDto studentDto);

    StudentDto getStudentById(Long id);

    Page<StudentDto> getAllStudents(Pageable pageable);

    StudentDto updateStudent(Long id, StudentRequestDto studentDto);

    void deleteStudent(Long id);

    List<StudentDetail> getStudentDetails();
    
}