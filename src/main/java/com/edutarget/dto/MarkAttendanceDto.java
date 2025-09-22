package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarkAttendanceDto {
    @NotBlank
    private String studentCode;
    @NotBlank
    private String status; // PRESENT/ABSENT/LATE/EXCUSED
    private String remark;
}
