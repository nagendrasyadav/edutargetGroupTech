package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppliedInstallmentDto {
    private Integer installmentNumber;
    private BigDecimal appliedAmount;
    private Boolean paid;
}
