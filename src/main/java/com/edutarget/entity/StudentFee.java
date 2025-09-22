package com.edutarget.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "student_fee", indexes = {
        @Index(name = "idx_student_fee_studentid", columnList = "student_id"),
        @Index(name = "idx_student_fee_fee_code", columnList = "fee_code")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentFee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fee_code", nullable = false, unique = true, length = 80)
    private String feeCode;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "student_code", length = 80)
    private String studentCode;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "course_code", length = 80)
    private String courseCode;

    @Column(name = "original_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal originalAmount;

    @Column(name = "discount_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal discountAmount;

    @Column(name = "final_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal finalAmount;

    @Column(name = "admission_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal admissionAmount;

    @Column(name = "pending_amount", precision = 12, scale = 2, nullable = false)
    private BigDecimal pendingAmount;

    @Column(name = "installment_count")
    private Integer installmentCount;

    @Column(name = "installment_mode", length = 20)
    private String installmentMode; // AUTO / MANUAL / NONE

    @Column(name = "status", length = 30)
    private String status; // ACTIVE / CLOSED / CANCELLED

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_by_code", length = 80)
    private String createdByCode;

    @Builder.Default
    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at")
    private Instant updatedAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "studentFee", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("number ASC")
    @Builder.Default
    private List<Installment> installments = new ArrayList<>();
}
