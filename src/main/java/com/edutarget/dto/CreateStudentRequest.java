package com.edutarget.dto;

import com.edutarget.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateStudentRequest {
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Past(message = "Date of birth must be a past date")
    private LocalDate dob;

    private Gender gender;

    @Email(message = "Invalid email")
    private String email;

    @Pattern(regexp = "^[0-9+\\- ]{7,20}$", message = "Invalid phone number")
    private String phone;

    private String address;

    @NotBlank(message = "Course code is required")
    private String courseCode;

    @NotBlank(message = "Academic year is required")
    private String academicYear;

    @DecimalMin(value = "0.0", inclusive = true)
    private Double discountGiven = 0.0;
}
