package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateExamRequest {
    @NotBlank
    private String name;
    private String description;
    private Long courseId;
    private Long batchId;
    private Integer totalMarks;
    private Integer passingMarks;
    private LocalDate examDate;
    private Integer durationMinutes;
}
