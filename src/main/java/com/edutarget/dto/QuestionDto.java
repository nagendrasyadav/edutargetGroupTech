package com.edutarget.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionDto {
    private Long id;
    private Long examId;
    private String questionText;
    private BigDecimal maxMarks;
    private String questionType;
    private String metadata;
}
