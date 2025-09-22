package com.edutarget.dto;

import com.edutarget.enums.Gender;
import com.edutarget.enums.StudentStatus;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentDto {
    private Long id;
    private String studentCode;
    private String firstName;
    private String lastName;
    private LocalDate dob;
    private Gender gender;
    private String email;
    private String phone;
    private String address;
    private String courseCode;
    private String academicYear;
    private StudentStatus status;
    private Double discountGiven;
    private Long createdBy;
    private String createdByCode;
    private Instant createdAt;
    private Instant updatedAt;
}
