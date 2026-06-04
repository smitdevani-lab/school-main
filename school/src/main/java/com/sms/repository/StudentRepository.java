package com.sms.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.sms.dto.StudentDetail;
import com.sms.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Query("SELECT new com.sms.dto.StudentDetail(" +
            "sc.schoolName, " +
            "ac.section, " +
            "s.firstName, " +
            "s.dateOfBirth, " +
            "s.rollNumber, " +
            "s.gender) " +
            "FROM Student s " +
            "JOIN s.academicClass ac " +
            "JOIN ac.school sc " +
            "Order by sc.schoolName, ac.section")
    List<StudentDetail> getStudentDetails();

    // @Query("""
    // SELECT new com.sms.dto.StudentDetail(
    // sc.schoolName,
    // ac.section,
    // s.firstName,
    // s.dateOfBirth,
    // s.rollNumber,
    // s.gender
    // )
    // FROM Student s
    // JOIN s.academicClass ac
    // JOIN ac.school sc
    // order by sc.schoolName, ac.section
    // """)
    // List<StudentDetail> getStudentDetails();

    Page<Student> findAll(Specification<Object> specFinal, Pageable pageable);

}
