package com.sms.controller;

import lombok.RequiredArgsConstructor;

import java.util.Collections;
import java.util.List;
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

    @PostMapping("/findall")
    public ResponseEntity<Map<String, Object>> getAllSchools(
            @RequestBody Map<String, List<String>> request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<String> fields = request.getOrDefault("fields", Collections.emptyList());
        return ResponseEntity.ok(schoolService.getAllSchools(fields, page, size));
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
