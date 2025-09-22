package com.edutarget.dto.reports;

import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceTrendDto {
    private String batchCode; // or batchId depending on input
    private List<AttendanceTrendPointDto> points;
}
