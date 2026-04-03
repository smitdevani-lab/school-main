package com.sms.entity;

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.sms.enums.BoardType;
import com.sms.enums.SchoolStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class School {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "school_name")
    private String schoolName;

    @Column(nullable = false, unique = true, name = "school_code")
    private String schoolCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "board_type", nullable = false)
    private BoardType boardType;

    @Column(name = "established_year")
    private Integer establishedYear;

    private String email;

    private String phone;

    @Column(length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SchoolStatus status;

    @CreatedDate
    @Column(nullable = false, updatable = false, name = "created_on")
    private LocalDateTime createdOn;

    @LastModifiedDate
    @Column(nullable = false, name = "modified_on")
    private LocalDateTime modifiedOn;

}
