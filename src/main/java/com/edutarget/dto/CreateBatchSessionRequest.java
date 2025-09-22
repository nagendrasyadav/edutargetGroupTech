package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateBatchSessionRequest {
    @NotNull
    private Long batchId;

    @NotNull
    private LocalDate date;

    private LocalTime startTime;
    private LocalTime endTime;
    private String topic;
    private Long facultyId;
}
