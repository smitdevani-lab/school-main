package com.sms.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AcademicClassDto {

    private Long id;

    private Integer grade;

    private String section;

    private String academicYear;

    private Integer capacity;

    private LocalDateTime createdOn;

    private LocalDateTime modifiedOn;

    private SchoolDto school;

}
