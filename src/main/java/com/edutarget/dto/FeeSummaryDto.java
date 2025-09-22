package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeeSummaryDto {
    private BigDecimal totalPaid;
    private BigDecimal totalDue;
    private Integer installmentsPaid;
    private Integer installmentsLeft;
    private LocalDate nextDueDate;
    private BigDecimal nextDueAmount;
}
