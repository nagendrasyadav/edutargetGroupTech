package com.edutarget.dto;

import lombok.*;

import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamDto {
    private String examCode;
    private String name;
    private String description;
    private Long courseId;
    private Long batchId;
    private Integer totalMarks;
    private Integer passingMarks;
    private LocalDate examDate;
    private Integer durationMinutes;
    private Boolean published;
    private Instant createdAt;
}
