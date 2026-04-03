package com.sms.service.impl;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;

import java.util.List;

import org.springframework.data.domain.Page;

import com.sms.dto.StudentDetail;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.entity.AcademicClass;
import com.sms.entity.Student;
import com.sms.mapper.StudentMapper;
import com.sms.repository.ClassRepository;
import com.sms.repository.StudentRepository;
import com.sms.service.IStudentService;
import com.sms.util.CommonConstant;

import jakarta.persistence.EntityNotFoundException;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements IStudentService {

    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final StudentMapper studentMapper;

    @Override
    public StudentDto createStudent(StudentRequestDto dto) {

        AcademicClass academicClass = classRepository.findById(dto.getAcademicClassId())
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.ACADAMIC_CLASS_NOT_FOUND));

        Student student = studentMapper.mapToEntity(dto);
        student.setAcademicClass(academicClass);

        return studentMapper.mapToDto(studentRepository.save(student));
    }

    @Override
    public StudentDto getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.STUDENT_NOT_FOUND));

        return studentMapper.mapToDto(student);
    }

    @Override
    public Page<StudentDto> getAllStudents(Pageable pageable) {
        return studentRepository.findAll(pageable)
                .map(studentMapper::mapToDto);
    }

    @Override
    public StudentDto updateStudent(Long id, StudentRequestDto dto) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(CommonConstant.STUDENT_NOT_FOUND));

        studentMapper.updateStudent(dto, student);

        return studentMapper.mapToDto(studentRepository.save(student));
    }

    @Override
    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new EntityNotFoundException(CommonConstant.STUDENT_NOT_FOUND);
        }
        studentRepository.deleteById(id);
    }

    @Override
    public List<StudentDetail> getStudentDetails() {
        return studentRepository.getStudentDetails();
    }

}
