package com.edutarget.service.impl;

import com.edutarget.dto.*;
import com.edutarget.entity.Attendance;
import com.edutarget.entity.BatchSession;
import com.edutarget.entity.Student;
import com.edutarget.entity.User;
import com.edutarget.exception.NotFoundException;
import com.edutarget.repository.AttendanceRepository;
import com.edutarget.repository.BatchSessionRepository;
import com.edutarget.repository.BatchRepository;
import com.edutarget.repository.StudentRepository;
import com.edutarget.service.contract.AttendanceService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Implementation of AttendanceService.
 * - Resolves studentId where possible (optional).
 * - Saves bulk attendance in a single transaction.
 */
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceServiceImpl.class);

    private final BatchSessionRepository sessionRepo;
    private final AttendanceRepository attendanceRepo;
    private final UserContextService userContextService;
    private final StudentRepository studentRepository; // optional, auto-wired if present
    private final BatchRepository batchRepository; // optional

    private String actorCode() {
        return userContextService.getCurrentUser().map(User::getUserCode).orElse("SYSTEM");
    }

    private Long actorId() {
        return userContextService.getCurrentUser().map(User::getId).orElse(null);
    }

    @Override
    @Transactional
    public BatchSessionDto createSession(com.edutarget.dto.CreateBatchSessionRequest req, String actorCode, Long actorId) {
        // optional validation: ensure batch exists
        if (batchRepository != null) {
            batchRepository.findById(req.getBatchId())
                    .orElseThrow(() -> new NotFoundException("Batch not found: " + req.getBatchId()));
        }

        BatchSession s = BatchSession.builder()
                .sessionCode("BS-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase())
                .batchId(req.getBatchId())
                .date(req.getDate())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .topic(req.getTopic())
                .facultyId(req.getFacultyId())
                .createdBy(actorId)
                .createdByCode(actorCode)
                .build();

        s = sessionRepo.save(s);

        log.info("Batch session created: {} by {}", s.getSessionCode(), actorCode());

        return BatchSessionDto.builder()
                .sessionId(s.getId())
                .sessionCode(s.getSessionCode())
                .batchId(s.getBatchId())
                .date(s.getDate())
                .startTime(s.getStartTime())
                .endTime(s.getEndTime())
                .topic(s.getTopic())
                .facultyId(s.getFacultyId())
                .build();
    }

    @Override
    @Transactional
    public void markAttendance(com.edutarget.dto.MarkAttendanceRequest req, String actorCode, Long actorId) {
        // ensure session exists
        BatchSession session = sessionRepo.findById(req.getSessionId())
                .orElseThrow(() -> new NotFoundException("Session not found: " + req.getSessionId()));

        List<Attendance> batch = new ArrayList<>(req.getMarks().size());

        for (MarkAttendanceDto m : req.getMarks()) {
            Long studentId = null;
            // try to resolve studentId if repository present
            if (studentRepository != null) {
                Optional<Student> sOpt = studentRepository.findByStudentCode(m.getStudentCode());
                if (sOpt.isPresent()) studentId = sOpt.get().getId();
            }

            Attendance a = Attendance.builder()
                    .studentId(studentId)
                    .studentCode(m.getStudentCode())
                    .batchId(session.getBatchId())
                    .sessionId(session.getId())
                    .status(m.getStatus())
                    .remark(m.getRemark())
                    .createdBy(actorId)
                    .createdByCode(actorCode)
                    .build();
            batch.add(a);
        }

        attendanceRepo.saveAll(batch);
        log.info("Saved {} attendance records for session {} by {}", batch.size(), req.getSessionId(), actorCode);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AttendanceRecordDto> listAttendanceForSession(Long sessionId, Pageable pageable) {
        // fetch all attendance for session; convert to DTO and return page
        List<Attendance> list = attendanceRepo.findBySessionId(sessionId);
        List<AttendanceRecordDto> dtoList = list.stream()
                .map(a -> AttendanceRecordDto.builder()
                        .id(a.getId())
                        .studentCode(a.getStudentCode())
                        .status(a.getStatus())
                        .remark(a.getRemark())
                        .createdAt(a.getCreatedAt())
                        .build())
                .collect(Collectors.toList());

        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), dtoList.size());
        List<AttendanceRecordDto> sub = start <= end ? dtoList.subList(start, end) : Collections.emptyList();

        return new PageImpl<>(sub, pageable, dtoList.size());
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceSummaryDto getStudentSummary(String studentCode, Instant from, Instant to) {
        // If student repo exists, resolve id
        Long studentId = null;
        if (studentRepository != null) {
            Optional<Student> s = studentRepository.findByStudentCode(studentCode);
            if (s.isPresent()) studentId = s.get().getId();
        }

        // If studentId is null, counts will use null; repository methods allow null studentId but they may need to be adjusted.
        long present = attendanceRepo.countByStudentIdAndStatusAndCreatedAtBetween(studentId, "PRESENT", from, to);
        long absent = attendanceRepo.countByStudentIdAndStatusAndCreatedAtBetween(studentId, "ABSENT", from, to);
        long late = attendanceRepo.countByStudentIdAndStatusAndCreatedAtBetween(studentId, "LATE", from, to);
        long excused = attendanceRepo.countByStudentIdAndStatusAndCreatedAtBetween(studentId, "EXCUSED", from, to);

        long total = present + absent + late + excused;
        double pct = total == 0 ? 0.0 : ((double) present * 100.0 / (double) total);
        double pctRounded = Math.round(pct * 100.0) / 100.0;

        return AttendanceSummaryDto.builder()
                .studentCode(studentCode)
                .present(present)
                .absent(absent)
                .late(late)
                .excused(excused)
                .attendancePercentage(pctRounded)
                .from(from)
                .to(to)
                .build();
    }

    // Optional helper getters for testing or ad-hoc repo access
    public Optional<BatchSession> findSessionById(Long id) {
        return sessionRepo.findById(id);
    }
}
