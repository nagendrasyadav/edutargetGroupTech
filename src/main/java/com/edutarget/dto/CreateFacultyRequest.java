package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateFacultyRequest {
    @NotBlank
    @Size(max = 150)
    private String name;

    @Email
    private String email;

    @Pattern(regexp = "^[0-9+\\- ]{7,20}$")
    private String phone;

    @Size(max = 150)
    private String subjectSpecialization;
}
