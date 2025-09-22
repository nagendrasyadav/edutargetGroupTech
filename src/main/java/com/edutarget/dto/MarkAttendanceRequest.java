package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MarkAttendanceRequest {
    @NotNull
    private Long sessionId;
    @NotEmpty
    private List<MarkAttendanceDto> marks;
}
