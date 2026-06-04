package com.sms.controller;

import java.io.ByteArrayInputStream;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.model.RequestData;
import com.sms.service.IStudentService;
import com.sms.util.ExcelGenerator;
import com.sms.util.ExcelHelper;

import lombok.RequiredArgsConstructor;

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

    @PostMapping("/fetch")
    public ResponseEntity<Object> fetchStudents(@RequestBody RequestData requestData) throws JsonProcessingException {
        return studentService.fetchStudents(requestData);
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


    @PostMapping("/import")
    public ResponseEntity<?> importExcel(
            @RequestParam("file") MultipartFile file) {

        if (!ExcelHelper.hasExcelFormat(file)) {

            return ResponseEntity.badRequest()
                    .body("Please upload Excel file");
        }

        studentService.importExcel(file);

        return ResponseEntity.ok("Excel data imported successfully");
    }

}
