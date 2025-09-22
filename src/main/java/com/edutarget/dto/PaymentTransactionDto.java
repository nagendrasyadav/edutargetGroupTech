package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentTransactionDto {
    private Long id;
    private Long installmentId;
    private BigDecimal amount;
    private String paymentMode;
    private String txReference;
    private String collectedByCode;
    private Instant createdAt;
}
