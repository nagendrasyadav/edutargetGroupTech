package com.edutarget.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateInstallmentsRequest {
    @NotNull
    private List<InstallmentCreateDto> installments;
}
