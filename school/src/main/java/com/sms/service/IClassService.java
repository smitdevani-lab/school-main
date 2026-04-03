package com.sms.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.sms.dto.AcademicClassDto;
import com.sms.dto.ClassRequestDto;

public interface IClassService {
    
    AcademicClassDto createClass(ClassRequestDto teacherRequestDto);

    AcademicClassDto getClassById(Long id);

    Page<AcademicClassDto> getAllClasss(Pageable pageable);

    AcademicClassDto updateClass(Long id, ClassRequestDto teacherRequestDto);

    void deleteClass(Long id);

}
