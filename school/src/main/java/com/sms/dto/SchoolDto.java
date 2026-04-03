package com.sms.dto;

import java.time.LocalDateTime;

import com.sms.enums.BoardType;
import com.sms.enums.SchoolStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SchoolDto {

    private Long id;

    private String schoolName;

    private String schoolCode;

    private BoardType boardType;

    private Integer establishedYear;

    private String email;

    private String phone;

    private String address;

    private SchoolStatus status;

    private LocalDateTime createdOn;

    private LocalDateTime modifiedOn;
    
}