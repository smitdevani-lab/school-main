package com.sms.controller;

import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sms.dto.SchoolDto;
import com.sms.service.ISchoolService;


@RestController
@RequestMapping("/schools")
@RequiredArgsConstructor
public class SchoolController {

    private final ISchoolService schoolService;

    @PostMapping
    public ResponseEntity<SchoolDto> createSchool(@RequestBody SchoolDto schoolDto) {
        return ResponseEntity.ok(schoolService.createSchool(schoolDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolDto> getSchool(@PathVariable Long id) {
        return ResponseEntity.ok(schoolService.getSchoolById(id));
    }

    @GetMapping
    public ResponseEntity<Page<SchoolDto>> getAllSchools(
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SchoolDto> schoolsPage = schoolService.getAllSchools(pageable);
        return ResponseEntity.ok(schoolsPage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SchoolDto> updateSchool(@PathVariable Long id, @RequestBody SchoolDto schoolDto) {
        return ResponseEntity.ok(schoolService.updateSchool(id, schoolDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSchool(@PathVariable Long id) {
        schoolService.deleteSchool(id);
        return ResponseEntity.noContent().build();
    }
    
    @PutMapping("update-code/{id}")
    public ResponseEntity<String> updateSchoolCode(@PathVariable Long id, @RequestBody Map<String, String> map) {
        schoolService.updateSchoolCode(id, map);
        return ResponseEntity.ok("Success");
    }

}
