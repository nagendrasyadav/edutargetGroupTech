package com.edutarget.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class CreateBatchRequest {
    @NotBlank
    @Size(max = 150)
    private String name;

    @NotNull
    private Long courseId;

    private Long facultyId;

    private LocalDate startDate;
    private LocalDate endDate;

    @Size(max = 50)
    private String daysOfWeek;

    @Size(max = 50)
    private String timeSlot;

    @Min(0)
    private Integer capacity = 0;
}
