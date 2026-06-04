package com.sms.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.sms.entity.AcademicClass;

public interface ClassRepository extends JpaRepository<AcademicClass, Long> {

}
