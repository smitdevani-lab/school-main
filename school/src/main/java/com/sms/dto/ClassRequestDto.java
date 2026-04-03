package com.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassRequestDto {
    
    private Long id;

    private Long schoolId;

    private Integer grade;

    private String section;

    private String academicYear;

    private Integer capacity;

}
