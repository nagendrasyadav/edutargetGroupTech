package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

/**
 * For simplicity we accept answers as a free-form payload and store attempt.
 * Grading is done separately via grade endpoint.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubmitAttemptRequest {
    @NotBlank
    private String studentCode;

    // Optionally you can allow answers details (left as JSON or list)
    private String answersJson;
}
