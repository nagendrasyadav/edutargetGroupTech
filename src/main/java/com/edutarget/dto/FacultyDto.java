package com.edutarget.dto;

import lombok.*;
import java.time.Instant;

@Data @AllArgsConstructor @NoArgsConstructor
public class FacultyDto {
    private Long id;
    private String facultyCode;
    private String name;
    private String email;
    private String phone;
    private String subjectSpecialization;
    private Instant createdAt;
    private Instant updatedAt;
}
