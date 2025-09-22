package com.edutarget.dto;

import lombok.*;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSummaryDto {
    private String studentCode;
    private long present;
    private long absent;
    private long late;
    private long excused;
    private double attendancePercentage;
    private Instant from;
    private Instant to;
}
