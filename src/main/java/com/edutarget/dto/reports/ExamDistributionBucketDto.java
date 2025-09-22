package com.edutarget.dto.reports;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamDistributionBucketDto {
    private String bucketLabel; // e.g. "0-10", "11-20"
    private Long count;
    private BigDecimal percentage; // 0-100
}
