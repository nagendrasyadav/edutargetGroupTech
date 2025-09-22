package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateQuestionRequest {
    @NotNull
    private Long examId;
    @NotBlank
    private String questionText;
    @NotNull
    private BigDecimal maxMarks;
    private String questionType;
    private String metadata; // optional JSON
}
