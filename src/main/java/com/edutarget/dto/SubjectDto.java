package com.edutarget.dto;

import lombok.*;
import java.time.Instant;

@Data @AllArgsConstructor @NoArgsConstructor
public class SubjectDto {
    private Long id;
    private String subjectCode;
    private String name;
    private Long courseId;
    private String courseCode;
    private Instant createdAt;
    private Instant updatedAt;
}
