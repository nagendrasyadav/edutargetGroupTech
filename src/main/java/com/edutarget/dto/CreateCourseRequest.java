package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateCourseRequest {
    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 2000)
    private String description;

    @NotBlank
    private String academicYear;
}
