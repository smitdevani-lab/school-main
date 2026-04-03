package com.sms.dto;

import java.time.LocalDate;

import com.sms.enums.Gender;

public class StudentDetail {

    private String schoolName;

    private String div;

    private String studentName;

    private LocalDate dob;

    private Integer rollNo;

    private Gender gender;

    public StudentDetail(String schoolName,
                         String div,
                         String studentName,
                         LocalDate dob,
                         Integer rollNo,
                         Gender gender) {

        this.schoolName = schoolName;
        this.div = div;
        this.studentName = studentName;
        this.dob = dob;
        this.rollNo = rollNo;
        this.gender = gender;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getDiv() {
        return div;
    }

    public String getStudentName() {
        return studentName;
    }

    public LocalDate getDob() {
        return dob;
    }

    public Integer getRollNo() {
        return rollNo;
    }

    public Gender getGender() {
        return gender;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public void setDiv(String div) {
        this.div = div;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public void setRollNo(Integer rollNo) {
        this.rollNo = rollNo;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    

}