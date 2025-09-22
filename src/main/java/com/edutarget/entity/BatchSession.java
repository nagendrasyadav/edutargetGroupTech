package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;
import java.time.Instant;

@Entity
@Table(name = "batch_session")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="session_code", nullable=false, unique=true, length=80)
    private String sessionCode;

    @Column(name="batch_id", nullable=false)
    private Long batchId;

    @Column(name="date", nullable=false)
    private LocalDate date;

    @Column(name="start_time")
    private LocalTime startTime;

    @Column(name="end_time")
    private LocalTime endTime;

    @Column(name="topic", length=255)
    private String topic;

    @Column(name="faculty_id")
    private Long facultyId;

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
