package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.reports.*;
import com.edutarget.entity.User;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.ReportService;
import com.edutarget.service.contract.UserContextService;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private static final Logger log = LoggerFactory.getLogger(ReportController.class);

    private final ReportService reportService;
    private final UserContextService userContextService;

    @GetMapping("/fees/outstanding")
    public ResponseEntity<ApiResponse> outstandingByCourse(
            @RequestParam @NotNull String courseCode,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        User u = opt.get();
        if (u.getStatus() != null && u.getStatus().name().equalsIgnoreCase("SUSPENDED"))
            throw new UserInactiveException("Inactive");

        CourseOutstandingDto dto = reportService.getOutstandingByCourse(courseCode, from, to);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", dto));
    }

    @GetMapping("/collector/{collectorId}")
    public ResponseEntity<ApiResponse> collectorPerformance(
            @PathVariable Long collectorId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to) {

        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        User u = opt.get();
        if (u.getStatus() != null && u.getStatus().name().equalsIgnoreCase("SUSPENDED"))
            throw new UserInactiveException("Inactive");

        CollectorPerformanceDto dto = reportService.getCollectorPerformance(collectorId, from, to);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", dto));
    }

    @GetMapping("/collector/top")
    public ResponseEntity<ApiResponse> topCollectors(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "5") int limit) {

        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        User u = opt.get();
        if (u.getStatus() != null && u.getStatus().name().equalsIgnoreCase("SUSPENDED"))
            throw new UserInactiveException("Inactive");

        List<CollectorPerformanceDto> list = reportService.listTopCollectors(from, to, limit);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", list));
    }

    @GetMapping("/attendance/trends")
    public ResponseEntity<ApiResponse> attendanceTrends(
            @RequestParam Long batchId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {

        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        User u = opt.get();
        if (u.getStatus() != null && u.getStatus().name().equalsIgnoreCase("SUSPENDED"))
            throw new UserInactiveException("Inactive");

        AttendanceTrendDto dto = reportService.getAttendanceTrends(batchId, from, to);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", dto));
    }

    @GetMapping("/exams/{examCode}/distribution")
    public ResponseEntity<ApiResponse> examDistribution(@PathVariable String examCode) {
        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        User u = opt.get();
        if (u.getStatus() != null && u.getStatus().name().equalsIgnoreCase("SUSPENDED"))
            throw new UserInactiveException("Inactive");

        ExamDistributionDto dto = reportService.getExamDistribution(examCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", dto));
    }
}
