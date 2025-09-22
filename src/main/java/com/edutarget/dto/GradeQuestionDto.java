package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeQuestionDto {
    @NotNull
    private Long questionId;
    @NotNull
    private BigDecimal marksAwarded;
    private String remark;
}
