package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultDto {
    private Long id;
    private Long questionId;
    private BigDecimal marksAwarded;
    private String remark;
    private Instant createdAt;
}
