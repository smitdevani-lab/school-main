package com.sms.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StudentRequestDto {
    
    private Long id;

    private Long academicClassId;

    private Integer rollNumber;

    private String firstName;

    private String lastName;

    private String gender;

    private LocalDate dateOfBirth;

    private LocalDate admissionDate;

    private String guardianName;

    private String guardianPhone;

    private String status;

}
