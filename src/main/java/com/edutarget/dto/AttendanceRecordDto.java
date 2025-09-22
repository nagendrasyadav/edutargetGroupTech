package com.edutarget.dto;

import lombok.*;

import java.time.Instant;

/**
 * DTO for returning attendance records to clients.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceRecordDto {
    private Long id;
    private String studentCode;
    private String status; // PRESENT/ABSENT/LATE/EXCUSED
    private String remark;
    private Instant createdAt;
}
