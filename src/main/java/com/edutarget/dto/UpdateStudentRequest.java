package com.edutarget.dto;

import com.edutarget.enums.Gender;
import com.edutarget.enums.StudentStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateStudentRequest {
    @NotBlank @Size(min = 2, max = 100)
    private String firstName;

    private String lastName;

    @Past
    private LocalDate dob;

    private Gender gender;

    @Email
    private String email;

    private String phone;

    private String address;

    @NotBlank
    private String courseCode;

    @NotBlank
    private String academicYear;

    private StudentStatus status;

    @DecimalMin(value = "0.0", inclusive = true)
    private Double discountGiven = 0.0;
}
