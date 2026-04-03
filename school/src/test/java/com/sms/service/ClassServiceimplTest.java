package com.sms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.mockito.Mockito.*;


import com.sms.dto.AcademicClassDto;
import com.sms.dto.ClassRequestDto;
import com.sms.entity.AcademicClass;
import com.sms.entity.School;
import com.sms.enums.SchoolStatus;
import com.sms.repository.ClassRepository;
import com.sms.repository.SchoolRepository;
import com.sms.service.impl.ClassServiceImpl;
import com.sms.util.CommonConstant;

@SpringBootTest(classes = ClassServiceImpl.class)
public class ClassServiceimplTest {
    
    @Autowired
    private IClassService classService;

    @MockitoBean
    private ClassRepository classRepository;

    @MockitoBean
    private SchoolRepository schoolRepository;

    @Test
    void testCreateClass() {
        when(schoolRepository.findById(1L)).thenReturn(Optional.of(buildSchool()));
        when(classRepository.save(any(AcademicClass.class))).thenReturn(buildAcademicClass());
        AcademicClassDto result = classService.createClass(buildAcademicClassDto());

        assertNotNull(result);
        verify(classRepository, times(1)).save(any(AcademicClass.class));
    }

    @Test
    void testCreateClass_School_Not_Found() {
        when(schoolRepository.findById(1L)).thenReturn(Optional.empty());
            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> classService.createClass(buildAcademicClassDto())
        );

        assertEquals(CommonConstant.SCHOOL_NOT_FOUND, exception.getMessage());

        verify(schoolRepository, times(1)).findById(1L);
    }

    @Test
    void testGetClassById_Found() {

        when(classRepository.findById(1L)).thenReturn(Optional.of(buildAcademicClass()));

        AcademicClassDto result = classService.getClassById(1L);

        assertNotNull(result);
        verify(classRepository, times(1)).findById(anyLong());
    }

    @Test
    void testGetClassById_NotFound(){

        when(classRepository.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> classService.getClassById(1L)
        );

        assertEquals(CommonConstant.ACADAMIC_CLASS_NOT_FOUND, exception.getMessage());

        verify(classRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllClasss() {

        Pageable pageable = PageRequest.of(0, 2);
        List<AcademicClass> classs = List.of(buildAcademicClass(), buildAcademicClass());

        Page<AcademicClass> classPage = new PageImpl<>(classs, pageable, classs.size());

        when(classRepository.findAll(pageable)).thenReturn(classPage);

        Page<AcademicClassDto> result = classService.getAllClasss(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());

        verify(classRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetAllClasss_EmptyResult() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<AcademicClass> emptyPage = Page.empty(pageable);

        when(classRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<AcademicClassDto> result = classService.getAllClasss(pageable);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(classRepository, times(1)).findAll(pageable);
    }

    @Test
    void testUpdateClass_Success() {

        Long classId = 1L;
        AcademicClass existingClass = buildAcademicClass();
        ClassRequestDto updateDto = buildAcademicClassDto();
        updateDto.setSection("Updated Section");

        when(classRepository.findById(classId))
                .thenReturn(Optional.of(existingClass));

        when(classRepository.save(any(AcademicClass.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AcademicClassDto result = classService.updateClass(classId, updateDto);

        assertNotNull(result);
        assertEquals("Updated Section", result.getSection());

        verify(classRepository, times(1)).findById(classId);
        verify(classRepository, times(1)).save(existingClass);
    }

    @Test
    void testUpdateClass_WhenNotFound_ShouldThrowException() {

        when(classRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> classService.updateClass(1L, buildAcademicClassDto())
        );

        assertEquals(CommonConstant.ACADAMIC_CLASS_NOT_FOUND, exception.getMessage());

        verify(classRepository, times(1)).findById(1L);
        verify(classRepository, never()).save(any());
    }

    @Test
    void testDeleteClass_Success() {

        Long classId = 1L;

        when(classRepository.existsById(classId))
            .thenReturn(true);

        doNothing().when(classRepository).deleteById(classId);

        classService.deleteClass(classId);

        verify(classRepository, times(1)).existsById(classId);
        verify(classRepository, times(1)).deleteById(classId);
    }

    @Test
    void testDeleteClass_WhenNotFound_ShouldThrowException() {

        when(classRepository.existsById(anyLong()))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> classService.deleteClass(1L)
        );

        assertEquals(CommonConstant.ACADAMIC_CLASS_NOT_FOUND, exception.getMessage());

        verify(classRepository, times(1)).existsById(1L);
        verify(classRepository, never()).deleteById(anyLong());
    }

    public AcademicClass buildAcademicClass(){
        AcademicClass academicClass = new AcademicClass();
        academicClass.setId(1L);
        return academicClass;
    }

    public ClassRequestDto buildAcademicClassDto(){
        ClassRequestDto classDto = new ClassRequestDto();
        classDto.setId(1L);
        classDto.setSchoolId(1L);
        return classDto;
    }

    public School buildSchool(){
        School school = new School();
        school.setId(1L);
        school.setSchoolCode("SCH001");
        school.setSchoolName("Greenwood High");
        school.setStatus(SchoolStatus.ACTIVE);
        return school;
    }
    
}
