package com.sms.service.impl;

import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.sms.dto.TeacherDto;
import com.sms.dto.TeacherRequestDto;
import com.sms.entity.School;
import com.sms.entity.Teacher;
import com.sms.enums.Status;
import com.sms.mapper.TeacherMapper;
import com.sms.repository.SchoolRepository;
import com.sms.repository.TeacherRepository;
import com.sms.service.ITeacherService;
import com.sms.util.CommonConstant;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements ITeacherService{
    
    private final TeacherRepository teacherRepository;
    private final SchoolRepository schoolRepository;

    @Override
    public TeacherDto createTeacher(TeacherRequestDto dto) {
        if(dto.getSchoolId() == null){
            throw new IllegalArgumentException(CommonConstant.SCHOOL_ID_MUST_NOT_BE_NULL);
        }

        School school = schoolRepository.findById(dto.getSchoolId())
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.SCHOOL_NOT_FOUND));

        Teacher teacher = TeacherMapper.MAPPER.mapToEntity(dto);
        teacher.setSchool(school);
        teacher.setStatus(Status.ACTIVE);

        return TeacherMapper.MAPPER.mapToDto(teacherRepository.save(teacher));
    }

    @Override
    public TeacherDto getTeacherById(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.TEACHER_NOT_FOUND));

        return TeacherMapper.MAPPER.mapToDto(teacher);
    }

    @Override
    public Page<TeacherDto> getAllTeachers(Pageable pageable) {
        return teacherRepository.findAll(pageable)
                .map(TeacherMapper.MAPPER::mapToDto);
    }

    @Override
    public TeacherDto updateTeacher(Long id, TeacherRequestDto dto) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.TEACHER_NOT_FOUND));

        teacher.setFirstName(dto.getFirstName());        
        teacher.setLastName(dto.getLastName());
        teacher.setEmail(dto.getEmail());
        teacher.setPhone(dto.getPhone());
        teacher.setQualification(dto.getQualification());
        teacher.setExperienceYears(dto.getExperienceYears());
        teacher.setJoiningDate(dto.getJoiningDate());
        teacher.setStatus(dto.getStatus());

        return TeacherMapper.MAPPER.mapToDto(teacherRepository.save(teacher));
    }

    @Override
    public void deleteTeacher(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new EntityNotFoundException(CommonConstant.TEACHER_NOT_FOUND);
        }
        teacherRepository.deleteById(id);
    }

}
