package com.edutarget.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lightweight DTO representing a created batch session.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BatchSessionDto {
    private Long sessionId;
    private String sessionCode;
    private Long batchId;
    private LocalDate date;
    private LocalTime startTime;
    private LocalTime endTime;
    private String topic;
    private Long facultyId;
}
