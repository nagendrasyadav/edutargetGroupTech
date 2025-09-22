package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GradeAttemptRequest {
    @NotNull
    private Long attemptId;

    @NotEmpty
    private List<GradeQuestionDto> grades;
}
