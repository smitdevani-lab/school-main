package com.sms.service;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.sms.dto.SchoolDto;

public interface ISchoolService {

    SchoolDto createSchool(SchoolDto schoolDto);

    SchoolDto getSchoolById(Long id);

    Map<String, Object> getAllSchools(List<String> fields, int page, int size);

    SchoolDto updateSchool(Long id, SchoolDto schoolDto);

    void deleteSchool(Long id);
    
    void updateSchoolCode(Long id, Map<String, String> map);
}