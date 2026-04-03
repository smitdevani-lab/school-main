package com.sms.controller;

import lombok.RequiredArgsConstructor;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sms.dto.StudentDetail;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.service.IStudentService;
import com.sms.util.ExcelGenerator;

@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final IStudentService studentService;

    @PostMapping
    public ResponseEntity<StudentDto> createStudent(@RequestBody StudentRequestDto studentDto) {
        return ResponseEntity.ok(studentService.createStudent(studentDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @GetMapping
    public ResponseEntity<Page<StudentDto>> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<StudentDto> studentsPage = studentService.getAllStudents(pageable);
        return ResponseEntity.ok(studentsPage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> updateStudent(@PathVariable Long id, @RequestBody StudentRequestDto studentDto) {
        return ResponseEntity.ok(studentService.updateStudent(id, studentDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // @GetMapping("/details")
    // public ResponseEntity<ByteArrayInputStream> getStudentDetails() {
    // return
    // ResponseEntity.ok(ExcelGenerator.studentsToExcel(studentService.getStudentDetails()));
    // }

    @GetMapping("/details")
    public ResponseEntity<byte[]> getStudentDetails() throws Exception {

        ByteArrayInputStream excelFile = ExcelGenerator.studentsToExcel(studentService.getStudentDetails());

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=students.xlsx");

        return ResponseEntity
                .ok()
                .headers(headers)
                .body(excelFile.readAllBytes());
    }

}
