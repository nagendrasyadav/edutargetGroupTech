package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.*;
import com.edutarget.entity.User;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.AttendanceService;
import com.edutarget.service.contract.UserContextService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/attendance")
@RequiredArgsConstructor
public class AttendanceController {
    private static final Logger log = LoggerFactory.getLogger(AttendanceController.class);

    private final AttendanceService attendanceService;
    private final UserContextService userContextService;

    @PostMapping("/session")
    public ResponseEntity<ApiResponse> createSession(@Valid @RequestBody CreateBatchSessionRequest req) {
        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE",401,"Unauthenticated",null));
        User u = opt.get();
        if (u.getStatus() != null && u.getStatus().name().equalsIgnoreCase("SUSPENDED")) throw new UserInactiveException("Inactive");
        BatchSessionDto dto = attendanceService.createSession(req, u.getUserCode(), u.getId());
        return ResponseEntity.status(201).body(new ApiResponse("SUCCESS",201,"Session created",dto));
    }

    @PostMapping("/session/{id}/mark")
    public ResponseEntity<ApiResponse> mark(@PathVariable Long id, @Valid @RequestBody MarkAttendanceRequest req) {
        Optional<User> opt = userContextService.getCurrentUser();
        if (opt.isEmpty()) return ResponseEntity.status(401).body(new ApiResponse("FAILURE",401,"Unauthenticated",null));
        User u = opt.get();
        attendanceService.markAttendance(req, u.getUserCode(), u.getId());
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Attendance recorded",null));
    }

    @GetMapping("/session/{id}")
    public ResponseEntity<ApiResponse> listSession(@PathVariable Long id, @RequestParam(defaultValue="0") int page,
                                                   @RequestParam(defaultValue="20") int size) {
        Page<AttendanceRecordDto> p = attendanceService.listAttendanceForSession(id, PageRequest.of(page,size));
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Attendance fetched",p));
    }

    @GetMapping("/student/{studentCode}/summary")
    public ResponseEntity<ApiResponse> studentSummary(@PathVariable String studentCode,
                                                      @RequestParam long fromEpoch,
                                                      @RequestParam long toEpoch) {
        AttendanceSummaryDto dto = attendanceService.getStudentSummary(studentCode, Instant.ofEpochMilli(fromEpoch), Instant.ofEpochMilli(toEpoch));
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Summary",dto));
    }
}
