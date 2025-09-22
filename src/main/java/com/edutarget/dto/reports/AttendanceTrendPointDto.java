package com.edutarget.dto.reports;

import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceTrendPointDto {
    private LocalDate date;
    private Long presentCount;
    private Long absentCount;
    private Long lateCount;
    private Long excusedCount;
}
