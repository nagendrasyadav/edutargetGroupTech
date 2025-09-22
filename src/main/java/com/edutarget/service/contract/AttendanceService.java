package com.edutarget.service.contract;

import com.edutarget.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;

public interface AttendanceService {
    BatchSessionDto createSession(CreateBatchSessionRequest req, String actorCode, Long actorId);
    void markAttendance(MarkAttendanceRequest req, String actorCode, Long actorId);
    Page<com.edutarget.dto.AttendanceRecordDto> listAttendanceForSession(Long sessionId, Pageable pageable);
    AttendanceSummaryDto getStudentSummary(String studentCode, Instant from, Instant to);
}
