package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "exam_question")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Lob
    @Column(name = "question_text")
    private String questionText;

    @Column(name = "max_marks", precision = 8, scale = 2)
    private BigDecimal maxMarks;

    @Column(name = "question_type", length = 50)
    private String questionType; // MCQ / SHORT / LONG / etc.

    @Column(name = "metadata", columnDefinition = "json")
    private String metadata; // optional JSON for options etc.

    @Builder.Default
    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;
}
