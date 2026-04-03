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

import com.sms.dto.StudentDto;
import com.sms.dto.StudentRequestDto;
import com.sms.entity.AcademicClass;
import com.sms.entity.Student;
import com.sms.enums.Gender;
import com.sms.enums.StudentStatus;
import com.sms.repository.ClassRepository;
import com.sms.repository.StudentRepository;
import com.sms.util.CommonConstant;

@SpringBootTest
public class StudentServiceImplTest {
    
    @Autowired
    private IStudentService studentService;

    @MockitoBean
    private StudentRepository studentRepository;

    @MockitoBean
    private ClassRepository classRepository;

    @Test
    void testCreateStudent() {
        when(classRepository.findById(anyLong())).thenReturn(Optional.of(buildAcademicClass()));
        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        StudentDto result = studentService.createStudent(buildStudentRequestDto());

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(studentRepository, times(1)).save(any(Student.class));
    }

    @Test
    void testGetStudentById_Found() {

        when(studentRepository.findById(1L)).thenReturn(Optional.of(buildStudent()));

        StudentDto result = studentService.getStudentById(1L);

        assertNotNull(result);
        assertEquals("John", result.getFirstName());
        verify(studentRepository, times(1)).findById(anyLong());
    }

    @Test
    void testGetStudentById_NotFound(){

        when(studentRepository.findById(anyLong())).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> studentService.getStudentById(1L)
        );

        assertEquals(CommonConstant.STUDENT_NOT_FOUND, exception.getMessage());

        verify(studentRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllStudents() {

        Pageable pageable = PageRequest.of(0, 2);
        List<Student> students = List.of(buildStudent(), buildStudent());

        Page<Student> studentPage = new PageImpl<>(students, pageable, students.size());

        when(studentRepository.findAll(pageable)).thenReturn(studentPage);

        Page<StudentDto> result = studentService.getAllStudents(pageable);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("John", result.getContent().get(0).getFirstName());

        verify(studentRepository, times(1)).findAll(pageable);
    }

    @Test
    void testGetAllStudents_EmptyResult() {

        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> emptyPage = Page.empty(pageable);

        when(studentRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<StudentDto> result = studentService.getAllStudents(pageable);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(studentRepository, times(1)).findAll(pageable);
    }

    @Test
    void testUpdateStudent_Success() {

        Long id = 1L;
        Student existingStudent = buildStudent();
        StudentRequestDto updateDto = buildStudentRequestDto();
        updateDto.setFirstName("Updated Student");

        when(studentRepository.findById(id))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        StudentDto result = studentService.updateStudent(id, updateDto);

        assertNotNull(result);
        assertEquals("Updated Student", result.getFirstName());

        verify(studentRepository, times(1)).findById(id);
        verify(studentRepository, times(1)).save(existingStudent);
    }

    @Test
    void testUpdateStudent_WhenNotFound_ShouldThrowException() {

        when(studentRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> studentService.updateStudent(1L, buildStudentRequestDto())
        );

        assertEquals(CommonConstant.STUDENT_NOT_FOUND, exception.getMessage());

        verify(studentRepository, times(1)).findById(1L);
        verify(studentRepository, never()).save(any());
    }

    @Test
    void testDeleteStudent_Success() {

        Long id = 1L;

        when(studentRepository.existsById(id))
                .thenReturn(true);

        doNothing().when(studentRepository).deleteById(id);

        studentService.deleteStudent(id);

        verify(studentRepository, times(1)).existsById(id);
        verify(studentRepository, times(1)).deleteById(id);
    }

    @Test
    void testDeleteStudent_WhenNotFound_ShouldThrowException() {

        when(studentRepository.existsById(anyLong()))
                .thenReturn(false);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> studentService.deleteStudent(1L)
        );

        assertEquals(CommonConstant.STUDENT_NOT_FOUND, exception.getMessage());

        verify(studentRepository, times(1)).existsById(1L);
        verify(studentRepository, never()).deleteById(anyLong());
    }

    public Student buildStudent(){
        Student student = new Student();
        student.setId(1L);
        student.setRollNumber(1);
        student.setFirstName("John");
        student.setGender(Gender.MALE);
        student.setGuardianName("Rohit Sharma");
        student.setGuardianName("9876543210");
        return student;
    }

    public StudentRequestDto buildStudentRequestDto(){
        StudentRequestDto studentRequestDto = new StudentRequestDto();
        studentRequestDto.setId(1L);
        studentRequestDto.setRollNumber(1);
        studentRequestDto.setFirstName("John");
        studentRequestDto.setGender(Gender.MALE.name());
        studentRequestDto.setGuardianName("Rohit Sharma");
        studentRequestDto.setGuardianName("9876543210");
        studentRequestDto.setStatus(StudentStatus.ACTIVE.name());
        studentRequestDto.setAcademicClassId(1L);
        return studentRequestDto;
    }

    public AcademicClass buildAcademicClass(){
        AcademicClass academicClass = new AcademicClass();
        academicClass.setId(1L);
        return academicClass;
    }

}
