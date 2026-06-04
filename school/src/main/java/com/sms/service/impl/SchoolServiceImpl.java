package com.sms.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.dto.SchoolDto;
import com.sms.entity.School;
import com.sms.enums.SchoolStatus;
import com.sms.mapper.SchoolMapper;
import com.sms.repository.SchoolRepository;
import com.sms.service.ISchoolService;
import com.sms.util.CommonConstant;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SchoolServiceImpl implements ISchoolService {

    private final SchoolRepository schoolRepository;
    private final SchoolMapper schoolMapper;
    private final ObjectMapper objectMapper;

    @Override
    public SchoolDto createSchool(SchoolDto dto) {
        if (schoolRepository.existsBySchoolCode(dto.getSchoolCode())) {
            throw new IllegalStateException(CommonConstant.SCHOOL_CODE_ALREADY_EXISTS);
        }

        School school = schoolMapper.mapToEntity(dto);
        school.setStatus(SchoolStatus.ACTIVE);
        return schoolMapper.mapToDto(schoolRepository.save(school));
    }

    @Override
    @Cacheable(value = "school", key = "#p0")
    public SchoolDto getSchoolById(Long id) {
        // System.out.println("DB HIT 🚨");
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.SCHOOL_NOT_FOUND));

        return schoolMapper.mapToDto(school);
    }

    @Override
    public Map<String, Object> getAllSchools(List<String> fields, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);

        Page<School> schoolPage = schoolRepository.findAll(pageable);
        List<Map<String, Object>> schools = schoolPage.getContent()
                .stream()
                .map(schoolMapper::mapToDto)
                .map(dto -> {
                    Map<String, Object> dtoMap = objectMapper.convertValue(dto, Map.class);
                    dtoMap.keySet().retainAll(fields);
                    return dtoMap;
                })
                .toList();

        Map<String, Object> response = new HashMap<>();
        response.put("schools", schools);
        response.put("page", schoolPage.getNumber());
        response.put("size", schoolPage.getSize());
        response.put("totalPages", schoolPage.getTotalPages());
        response.put("totalElements", schoolPage.getTotalElements());

        return response;
    }

    @Override
    @CachePut(value = "school", key = "#p0")
    public SchoolDto updateSchool(Long id, SchoolDto dto) {
        School school = schoolRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.SCHOOL_NOT_FOUND));

        schoolMapper.updateSchool(dto, school);

        return schoolMapper.mapToDto(schoolRepository.save(school));
    }

    @Override
    @CacheEvict(value = "school", key = "#p0")
    public void deleteSchool(Long id) {
        if (!schoolRepository.existsById(id)) {
            throw new EntityNotFoundException(CommonConstant.SCHOOL_NOT_FOUND);
        }
        schoolRepository.deleteById(id);
    }

    @Override
    // @CachePut(value = "school", key = "#p0")
    public void updateSchoolCode(Long id, Map<String, String> map) {
        // School school = schoolRepository.findById(id)
        // .orElseThrow(() -> new
        // EntityNotFoundException(CommonConstant.SCHOOL_NOT_FOUND));
        schoolRepository.updateSchoolCode(id, map.get("schoolCode"));

    }

}
