package com.sms.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sms.entity.Teacher;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long>{

    Page<Teacher> findAll(Pageable pageable);

}
