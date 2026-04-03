package com.sms.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.sms.enums.Status;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeacherDto {
    
    private Long id;

    private String firstName;

    private String lastName;

    private String email;

    private String phone;

    private String qualification;

    private Integer experienceYears;

    private LocalDate joiningDate;

    private Status status;

    private LocalDateTime createdOn;

    private LocalDateTime modifiedOn;

    private SchoolDto school;
    
}
