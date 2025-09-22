package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateFeeRequest {

    @NotBlank
    private String studentCode;

    @NotBlank
    private String courseCode;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal originalAmount;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal discountAmount;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal admissionAmount;

    @NotBlank
    private String installmentMode; // "AUTO", "MANUAL", "NONE"

    // for AUTO
    private Integer installmentCount;
    private String firstDueDate; // ISO date string

}
