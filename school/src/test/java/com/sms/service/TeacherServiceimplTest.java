package com.sms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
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

import com.sms.dto.TeacherDto;
import com.sms.dto.TeacherRequestDto;
import com.sms.entity.School;
import com.sms.entity.Teacher;
import com.sms.enums.SchoolStatus;
import com.sms.repository.SchoolRepository;
import com.sms.repository.TeacherRepository;
import com.sms.service.impl.TeacherServiceImpl;
import com.sms.util.CommonConstant;

@SpringBootTest(classes = TeacherServiceImpl.class)
public class TeacherServiceimplTest {
    
    @Autowired
    private ITeacherService teacherService;

    @MockitoBean
    private TeacherRepository teacherRepository;

    @MockitoBean
    private SchoolRepository schoolRepository;

    @Test
    void testCreateTeacher() {
        when(schoolRepository.findById(1L)).thenReturn(Optional.of(buildSchool()));
        when(teacherRepository.save(any(Teacher.class))).thenReturn(buildTeacher());
        TeacherDto result = teacherService.createTeacher(buildTeacherDto());

        assertNotNull(result);
        verify(teacherRepository, times(1)).save(any(Teacher.class));
    }

    @Test
    void testCreateTeacher_School_Not_Found() {
        when(schoolRepository.findById(1L)).thenReturn(Optional.empty());
            RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> teacherService.createTeacher(buildTeacherDto())
        );

        assertEquals(CommonConstant.SCHOOL_NOT_FOUND, exception.getMessage());

        verify(schoolRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTeacherById_Found() {

        when(teacherRepository.findById(1L)).thenReturn(Optional.of(buildTeacher()));

        TeacherDto result = teacherService.getTeacherById(1L);

        assertNotNull(result);
        verify(teacherRepository, times(1)).findById(anyLong());
    }

    @Test
    void testGetTeacherById_NotFound(){

        when(teacherRepository.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> teacherService.getTeacherById(1L)
        );

        assertEquals(CommonConstant.TEACHER_NOT_FOUND, exception.getMessage());

        verify(teacherRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllTeachers() {

        Pageable pageable = PageRequest.of(0, 2);
        List<Teacher> teachers = List.of(buildTeacher(), buildTeacher());

        Page<Teacher> teacherPage = new PageImpl<>(teachers, pageable, teachers.size());

        when(teacherRepository.findAll(pageable)).thenReturn(teacherPage);

        Page<TeacherDto> result = teacherService.getAllTeachers(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());

        verify(teacherRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetAllTeachers_EmptyResult() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Teacher> emptyPage = Page.empty(pageable);

        when(teacherRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<TeacherDto> result = teacherService.getAllTeachers(pageable);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(teacherRepository, times(1)).findAll(pageable);
    }

    @Test
    void testUpdateTeacher_Success() {

        Long id = 1L;
        Teacher existingTeacher = buildTeacher();
        TeacherRequestDto updateDto = buildTeacherDto();
        updateDto.setFirstName("Updated First Name");

        when(teacherRepository.findById(id))
                .thenReturn(Optional.of(existingTeacher));

        when(teacherRepository.save(any(Teacher.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TeacherDto result = teacherService.updateTeacher(id, updateDto);

        assertNotNull(result);
        assertEquals("Updated First Name", result.getFirstName());

        verify(teacherRepository, times(1)).findById(id);
        verify(teacherRepository, times(1)).save(existingTeacher);
    }

    @Test
    void testUpdateTeacher_WhenNotFound_ShouldThrowException() {

        when(teacherRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> teacherService.updateTeacher(1L, buildTeacherDto())
        );

        assertEquals(CommonConstant.TEACHER_NOT_FOUND, exception.getMessage());

        verify(teacherRepository, times(1)).findById(1L);
        verify(teacherRepository, never()).save(any());
    }

    @Test
    void testDeleteTeacher_Success() {

        Long id = 1L;

        when(teacherRepository.existsById(id))
            .thenReturn(true);

        doNothing().when(teacherRepository).deleteById(id);

        teacherService.deleteTeacher(id);

        verify(teacherRepository, times(1)).existsById(id);
        verify(teacherRepository, times(1)).deleteById(id);
    }

    @Test
    void testDeleteTeacher_WhenNotFound_ShouldThrowException() {

        when(teacherRepository.existsById(anyLong()))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> teacherService.deleteTeacher(1L)
        );

        assertEquals(CommonConstant.TEACHER_NOT_FOUND, exception.getMessage());

        verify(teacherRepository, times(1)).existsById(1L);
        verify(teacherRepository, never()).deleteById(anyLong());
    }

    public Teacher buildTeacher(){
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setEmail("teacher@gmail.com");
        return teacher;
    }

    public TeacherRequestDto buildTeacherDto(){
        TeacherRequestDto teacherDto = new TeacherRequestDto();
        teacherDto.setId(1L);
        teacherDto.setSchoolId(1L);
        teacherDto.setEmail("teacher@gmail.com");
        return teacherDto;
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
