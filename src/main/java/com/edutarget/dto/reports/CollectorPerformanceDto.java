package com.edutarget.dto.reports;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollectorPerformanceDto {
    private Long collectorId;
    private String collectorCode; // optional if you have it
    private BigDecimal totalCollected;
    private Long transactionsCount;
}
