package com.sms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;

import com.sms.entity.School;

import java.util.Optional;

public interface SchoolRepository extends JpaRepository<School, Long> {

    Optional<School> findBySchoolCode(String schoolCode);

    boolean existsBySchoolCode(String schoolCode);  

    Page<School> findAll(Pageable pageable);

    @Procedure(procedureName = "update_school_code")
    void updateSchoolCode(Long p_id, String p_school_code);
    
}
