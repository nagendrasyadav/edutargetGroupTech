package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateSubjectRequest {
    @NotBlank
    @Size(max = 150)
    private String name;

    @NotNull
    private Long courseId;
}
