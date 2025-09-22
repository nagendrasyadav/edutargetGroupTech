package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplyPaymentResultDto {
    private List<AppliedInstallmentDto> applied;
    private BigDecimal pendingAmount;
    private Integer installmentsLeft;
}
