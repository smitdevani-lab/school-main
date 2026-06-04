package com.sms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import com.sms.dto.SchoolDto;
import com.sms.entity.School;
import com.sms.enums.SchoolStatus;
import com.sms.repository.SchoolRepository;
import com.sms.util.CommonConstant;

@SpringBootTest(properties = "spring.cache.type=none")
public class SchoolServiceImplTest {

    @Autowired
    private ISchoolService schoolService;

    @MockitoBean
    private SchoolRepository schoolRepository;

    @Test
    void testCreateSchool() {
        when(schoolRepository.existsBySchoolCode(anyString())).thenReturn(Boolean.FALSE);
        when(schoolRepository.save(any(School.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SchoolDto result = schoolService.createSchool(buildSchoolDto());

        assertNotNull(result);
        assertEquals("Greenwood High", result.getSchoolName());
        verify(schoolRepository, times(1)).save(any(School.class));
    }

    @Test
    void testCreateSchool_WhenSchoolCodeAlreadyExists() {

        when(schoolRepository.existsBySchoolCode(anyString())).thenReturn(Boolean.TRUE);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> schoolService.createSchool(buildSchoolDto()));
        assertEquals(CommonConstant.SCHOOL_CODE_ALREADY_EXISTS, exception.getMessage());

        verify(schoolRepository, never()).save(any(School.class));
    }

    @Test
    void testGetSchoolById_Found() {

        when(schoolRepository.findById(1L)).thenReturn(Optional.of(buildSchool()));

        SchoolDto result = schoolService.getSchoolById(1L);

        assertNotNull(result);
        assertEquals("Greenwood High", result.getSchoolName());
        verify(schoolRepository, times(1)).findById(anyLong());
    }

    @Test
    void testGetSchoolById_NotFound() {

        when(schoolRepository.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> schoolService.getSchoolById(1L));

        assertEquals(CommonConstant.SCHOOL_NOT_FOUND, exception.getMessage());

        verify(schoolRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllSchools() {

        Pageable pageable = PageRequest.of(0, 2);

        List<School> schools = List.of(buildSchool(), buildSchool());

        Page<School> schoolPage = new PageImpl<>(schools, pageable, schools.size());

        when(schoolRepository.findAll(pageable)).thenReturn(schoolPage);

        Map<String, Object> result = schoolService.getAllSchools(
                List.of("schoolName", "schoolCode"),
                0,
                2);

        assertNotNull(result);

        List<Map<String, Object>> schoolList = (List<Map<String, Object>>) result.get("schools");

        assertEquals(2, schoolList.size());

        assertEquals("Greenwood High", schoolList.get(0).get("schoolName"));

        verify(schoolRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetAllSchools_EmptyResult() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<School> emptyPage = Page.empty(pageable);

        when(schoolRepository.findAll(pageable)).thenReturn(emptyPage);

        schoolService.getAllSchools(List.of("schoolName", "schoolCode"), 0, 10);

        assertTrue(emptyPage.getContent().isEmpty());
        assertEquals(0, emptyPage.getTotalElements());

        verify(schoolRepository, times(1)).findAll(pageable);
    }

    @Test
    void testUpdateSchool_Success() {

        Long id = 1L;
        School existingSchool = buildSchool();
        SchoolDto updateDto = buildSchoolDto();
        updateDto.setSchoolName("Updated School");

        when(schoolRepository.findById(id))
                .thenReturn(Optional.of(existingSchool));

        when(schoolRepository.save(any(School.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SchoolDto result = schoolService.updateSchool(id, updateDto);

        assertNotNull(result);
        assertEquals("Updated School", result.getSchoolName());

        verify(schoolRepository, times(1)).findById(id);
        verify(schoolRepository, times(1)).save(existingSchool);
    }

    @Test
    void testUpdateSchool_WhenNotFound_ShouldThrowException() {

        when(schoolRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> schoolService.updateSchool(1L, buildSchoolDto()));

        assertEquals(CommonConstant.SCHOOL_NOT_FOUND, exception.getMessage());

        verify(schoolRepository, times(1)).findById(1L);
        verify(schoolRepository, never()).save(any());
    }

    @Test
    void testDeleteSchool_Success() {

        Long id = 1L;

        when(schoolRepository.existsById(id))
                .thenReturn(true);

        doNothing().when(schoolRepository).deleteById(id);

        schoolService.deleteSchool(id);

        verify(schoolRepository, times(1)).existsById(id);
        verify(schoolRepository, times(1)).deleteById(id);
    }

    @Test
    void testDeleteSchool_WhenNotFound_ShouldThrowException() {

        when(schoolRepository.existsById(anyLong()))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> schoolService.deleteSchool(1L));

        assertEquals(CommonConstant.SCHOOL_NOT_FOUND, exception.getMessage());

        verify(schoolRepository, times(1)).existsById(1L);
        verify(schoolRepository, never()).deleteById(anyLong());
    }

    public School buildSchool() {
        School school = new School();
        school.setId(1L);
        school.setSchoolCode("SCH001");
        school.setSchoolName("Greenwood High");
        school.setStatus(SchoolStatus.ACTIVE);
        return school;
    }

    public SchoolDto buildSchoolDto() {
        SchoolDto schoolDto = new SchoolDto();
        schoolDto.setId(1L);
        schoolDto.setSchoolCode("SCH001");
        schoolDto.setSchoolName("Greenwood High");
        schoolDto.setStatus(SchoolStatus.ACTIVE);
        return schoolDto;
    }

}
