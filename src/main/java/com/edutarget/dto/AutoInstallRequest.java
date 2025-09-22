package com.edutarget.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutoInstallRequest {
    @NotNull
    @Min(1)
    private Integer count;
    // ISO date string for first due
    private String firstDueDate;
    // interval unit optional (MONTHS default). We'll support MONTHS only in impl for now.
}
