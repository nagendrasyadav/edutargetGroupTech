package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptDto {
    private String attemptCode;
    private String studentCode;
    private Instant submittedAt;
    private BigDecimal totalScore;
    private Boolean graded;
}
