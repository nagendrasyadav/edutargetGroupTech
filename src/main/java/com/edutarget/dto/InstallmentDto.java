package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InstallmentDto {
    private Integer number;
    private BigDecimal amount;
    private LocalDate dueDate;
    private Boolean paid;
    private BigDecimal paidAmount;
    private Instant paidDate;
    private String collectedByCode;
}
