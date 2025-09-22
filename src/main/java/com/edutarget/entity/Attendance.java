package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "attendance")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="student_id", nullable=false)
    private Long studentId;
    @Column(name="student_code", length=80)
    private String studentCode;

    @Column(name="batch_id", nullable=false)
    private Long batchId;

    @Column(name="session_id")
    private Long sessionId;

    @Column(name="status", nullable=false, length=20)
    private String status; // PRESENT/ABSENT/LATE/EXCUSED

    @Column(name="remark", length=500)
    private String remark;

    @Column(name="created_by")
    private Long createdBy;
    @Column(name="created_by_code", length=80)
    private String createdByCode;

    @Builder.Default
    @Column(name="created_at", updatable=false)
    private Instant createdAt = Instant.now();

    @Column(name="updated_at")
    private Instant updatedAt;

    @Version
    private Long version;
}
