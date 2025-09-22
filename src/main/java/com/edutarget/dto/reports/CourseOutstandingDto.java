package com.edutarget.dto.reports;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseOutstandingDto {
    private String courseCode;
    private BigDecimal totalOutstanding;
    private Long studentsWithPending;
}
