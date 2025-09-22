package com.edutarget.dto;

import lombok.*;
import java.time.Instant;
import java.time.LocalDate;

@Data @AllArgsConstructor @NoArgsConstructor
public class BatchDto {
    private Long id;
    private String batchCode;
    private String name;
    private Long courseId;
    private String courseCode;
    private Long facultyId;
    private String facultyCode;
    private LocalDate startDate;
    private LocalDate endDate;
    private String daysOfWeek;
    private String timeSlot;
    private Integer capacity;
    private Instant createdAt;
    private Instant updatedAt;
}
