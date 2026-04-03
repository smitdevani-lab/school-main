package com.sms.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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

import com.sms.dto.AcademicClassDto;
import com.sms.dto.ClassRequestDto;
import com.sms.service.IClassService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/classes")
@RequiredArgsConstructor
public class ClassController {
    
    private final IClassService teacherService;

    @PostMapping
    public ResponseEntity<AcademicClassDto> createClass(@RequestBody ClassRequestDto classRequestDto) {
        return ResponseEntity.ok(teacherService.createClass(classRequestDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AcademicClassDto> getClass(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getClassById(id));
    }

    @GetMapping
    public ResponseEntity<Page<AcademicClassDto>> getAllClasss(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AcademicClassDto> teachersPage = teacherService.getAllClasss(pageable);
        return ResponseEntity.ok(teachersPage);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AcademicClassDto> updateClass(@PathVariable Long id, @RequestBody ClassRequestDto classRequestDto) {
        return ResponseEntity.ok(teacherService.updateClass(id, classRequestDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long id) {
        teacherService.deleteClass(id);
        return ResponseEntity.noContent().build();
    }

}
