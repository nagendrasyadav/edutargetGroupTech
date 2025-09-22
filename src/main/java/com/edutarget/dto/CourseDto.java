package com.edutarget.dto;

import lombok.*;
import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourseDto {
    private Long id;
    private String courseCode;
    private String name;
    private String description;
    private String academicYear;
    private Instant createdAt;
    private Instant updatedAt;
}
