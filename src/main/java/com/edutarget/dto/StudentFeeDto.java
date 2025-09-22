package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentFeeDto {
    private String feeCode;
    private String studentCode;
    private String courseCode;
    private BigDecimal originalAmount;
    private BigDecimal discountAmount;
    private BigDecimal finalAmount;
    private BigDecimal admissionAmount;
    private BigDecimal pendingAmount;
    private Integer installmentCount;
    private String installmentMode;
    private String status;
    private List<InstallmentDto> installments;
    private FeeSummaryDto summary;
    private Instant createdAt;
    private String createdByCode;
}
