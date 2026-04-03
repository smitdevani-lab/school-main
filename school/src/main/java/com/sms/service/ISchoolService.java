package com.sms.service;

import org.springframework.data.domain.Pageable;

import java.util.Map;

import org.springframework.data.domain.Page;

import com.sms.dto.SchoolDto;

public interface ISchoolService {

    SchoolDto createSchool(SchoolDto schoolDto);

    SchoolDto getSchoolById(Long id);

    Page<SchoolDto> getAllSchools(Pageable pageable);

    SchoolDto updateSchool(Long id, SchoolDto schoolDto);

    void deleteSchool(Long id);
    
    void updateSchoolCode(Long id, Map<String, String> map);
}