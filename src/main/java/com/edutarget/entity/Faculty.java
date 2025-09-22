package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "faculty")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Faculty {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="faculty_code", nullable = false, unique = true, length = 80)
    private String facultyCode;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 200, unique = true)
    private String email;

    @Column(length = 30, unique = true)
    private String phone;

    @Column(name = "subject_specialization", length = 150)
    private String subjectSpecialization;

    @Builder.Default
    @Column(name = "created_at")
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;
}
