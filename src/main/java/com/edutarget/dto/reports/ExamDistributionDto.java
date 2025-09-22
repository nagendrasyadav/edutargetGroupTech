package com.edutarget.dto.reports;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamDistributionDto {
    private String examCode;
    private Integer totalMarks;
    private List<ExamDistributionBucketDto> buckets;
    private Long totalAttempts;
}
