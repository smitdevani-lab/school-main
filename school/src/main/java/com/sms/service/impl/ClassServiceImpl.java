package com.sms.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.sms.dto.AcademicClassDto;
import com.sms.dto.ClassRequestDto;
import com.sms.entity.School;
import com.sms.entity.AcademicClass;
import com.sms.mapper.ClassMapper;
import com.sms.repository.SchoolRepository;
import com.sms.service.IClassService;
import com.sms.repository.ClassRepository;
import com.sms.util.CommonConstant;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements IClassService{
    
    private final ClassRepository classRepository;
    private final SchoolRepository schoolRepository;

    @Override
    public AcademicClassDto createClass(ClassRequestDto dto) {
        if(dto.getSchoolId() == null){
            throw new EntityNotFoundException(CommonConstant.SCHOOL_ID_MUST_NOT_BE_NULL);
        }

        School school = schoolRepository.findById(dto.getSchoolId())
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.SCHOOL_NOT_FOUND));

        AcademicClass academicClass = ClassMapper.MAPPER.mapToEntity(dto);
        academicClass.setSchool(school);

        return ClassMapper.MAPPER.mapToDto(classRepository.save(academicClass));
    }

    @Override
    public AcademicClassDto getClassById(Long classId) {
        AcademicClass academicClass = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.ACADAMIC_CLASS_NOT_FOUND));

        return ClassMapper.MAPPER.mapToDto(academicClass);
    }

    @Override
    public Page<AcademicClassDto> getAllClasss(Pageable pageable) {
        return classRepository.findAll(pageable)
                .map(ClassMapper.MAPPER::mapToDto);
    }

    @Override
    public AcademicClassDto updateClass(Long classId, ClassRequestDto dto) {
        AcademicClass academicClass = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.ACADAMIC_CLASS_NOT_FOUND));

        academicClass.setGrade(dto.getGrade());        
        academicClass.setAcademicYear(dto.getAcademicYear());
        academicClass.setSection(dto.getSection());
        academicClass.setCapacity(dto.getCapacity());

        return ClassMapper.MAPPER.mapToDto(classRepository.save(academicClass));
    }

    @Override
    public void deleteClass(Long classId) {
        if (!classRepository.existsById(classId)) {
            throw new EntityNotFoundException(CommonConstant.ACADAMIC_CLASS_NOT_FOUND);
        }
        classRepository.deleteById(classId);
    }

}
