package com.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sms.entity.AcademicClass;

// @Repository
public interface ClassRepository extends JpaRepository<AcademicClass, Long>{
    
}
