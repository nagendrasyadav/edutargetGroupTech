package com.edutarget.service.contract;

import com.edutarget.dto.reports.*;

import java.time.LocalDate;
import java.time.Instant;
import java.util.List;

public interface ReportService {

    /**
     * Outstanding fees for a single course (aggregate).
     */
    CourseOutstandingDto getOutstandingByCourse(String courseCode, Instant from, Instant to);

    /**
     * Top collectors in a date range, or single collector performance.
     */
    CollectorPerformanceDto getCollectorPerformance(Long collectorId, Instant from, Instant to);

    /**
     * Aggregate collectors ranking (top N)
     */
    List<CollectorPerformanceDto> listTopCollectors(Instant from, Instant to, int limit);

    /**
     * Attendance trend for a batch between dates (daily buckets).
     */
    AttendanceTrendDto getAttendanceTrends(Long batchId, LocalDate from, LocalDate to);

    /**
     * Exam performance distribution into buckets
     */
    ExamDistributionDto getExamDistribution(String examCode);
}
