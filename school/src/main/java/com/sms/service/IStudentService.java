package com.sms.service;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import com.sms.dto.StudentDetail;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.model.RequestData;
import com.sms.util.ValidationUtil;

public interface IStudentService extends ValidationUtil {

    StudentDto createStudent(StudentRequestDto studentDto);

    StudentDto getStudentById(Long id);

    ResponseEntity<Object> fetchStudents(RequestData requestData);

    StudentDto updateStudent(Long id, StudentRequestDto studentDto);

    void deleteStudent(Long id);

    List<StudentDetail> getStudentDetails();

    void importExcel(MultipartFile file);

}