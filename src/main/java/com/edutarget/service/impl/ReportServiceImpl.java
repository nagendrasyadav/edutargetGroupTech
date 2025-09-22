package com.edutarget.service.impl;

import com.edutarget.dto.reports.*;
import com.edutarget.entity.Exam;
import com.edutarget.repository.*;
import com.edutarget.service.contract.ReportService;
import com.edutarget.service.contract.UserContextService;
import com.edutarget.exception.NotFoundException;
import com.edutarget.repository.ExamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final StudentFeeRepository studentFeeRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final AttendanceRepository attendanceRepository;
    private final ExamAttemptRepository examAttemptRepository;
    private final ExamRepository examRepository;
    private final UserContextService userContextService;

    private Timestamp toTs(Instant i) {
        return i == null ? null : Timestamp.from(i);
    }

    @Override
    @Transactional(readOnly = true)
    public CourseOutstandingDto getOutstandingByCourse(String courseCode, Instant from, Instant to) {
        BigDecimal total = studentFeeRepository.sumPendingByCourseBetween(courseCode, toTs(from), toTs(to));
        if (total == null) total = BigDecimal.ZERO;
        Long cnt = studentFeeRepository.countStudentsWithPendingByCourse(courseCode);
        return CourseOutstandingDto.builder()
                .courseCode(courseCode)
                .totalOutstanding(total)
                .studentsWithPending(cnt == null ? 0L : cnt)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public CollectorPerformanceDto getCollectorPerformance(Long collectorId, Instant from, Instant to) {
        BigDecimal total = paymentTransactionRepository.sumAmountByCollectorBetween(collectorId, toTs(from), toTs(to));
        Long count = paymentTransactionRepository.countByCollectorBetween(collectorId, toTs(from), toTs(to));
        return CollectorPerformanceDto.builder()
                .collectorId(collectorId)
                .totalCollected(total == null ? BigDecimal.ZERO : total)
                .transactionsCount(count == null ? 0L : count)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CollectorPerformanceDto> listTopCollectors(Instant from, Instant to, int limit) {
        List<Object[]> rows = paymentTransactionRepository.findTotalCollectedGroupByCollector(toTs(from), toTs(to));
        List<CollectorPerformanceDto> out = new ArrayList<>();
        for (Object[] r : rows) {
            Long collectorId = r[0] == null ? null : ((Number) r[0]).longValue();
            BigDecimal total = r[1] == null ? BigDecimal.ZERO : new BigDecimal(r[1].toString());
            Long txnCount = r[2] == null ? 0L : ((Number) r[2]).longValue();
            out.add(CollectorPerformanceDto.builder()
                    .collectorId(collectorId)
                    .totalCollected(total)
                    .transactionsCount(txnCount)
                    .build());
        }
        // limit
        return out.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceTrendDto getAttendanceTrends(Long batchId, LocalDate from, LocalDate to) {
        // normalize bounds
        LocalDate now = LocalDate.now();
        if (from == null) from = now.minusDays(30);
        if (to == null) to = now;
        List<Object[]> rows = attendanceRepository.countStatusByBatchAndDateBetween(batchId, from, to);

        // map date -> status -> count
        Map<LocalDate, Map<String, Long>> map = new LinkedHashMap<>();
        for (Object[] r : rows) {
            LocalDate date = r[0] == null ? null : ((java.sql.Date) r[0]).toLocalDate();
            String status = r[1] == null ? "UNKNOWN" : r[1].toString();
            Long cnt = r[2] == null ? 0L : ((Number) r[2]).longValue();
            map.computeIfAbsent(date, d -> new HashMap<>()).put(status, cnt);
        }

        // fill points for each day in range
        List<AttendanceTrendPointDto> points = new ArrayList<>();
        LocalDate cursor = from;
        while (!cursor.isAfter(to)) {
            Map<String, Long> byStatus = map.getOrDefault(cursor, Collections.emptyMap());
            points.add(AttendanceTrendPointDto.builder()
                    .date(cursor)
                    .presentCount(byStatus.getOrDefault("PRESENT", 0L))
                    .absentCount(byStatus.getOrDefault("ABSENT", 0L))
                    .lateCount(byStatus.getOrDefault("LATE", 0L))
                    .excusedCount(byStatus.getOrDefault("EXCUSED", 0L))
                    .build());
            cursor = cursor.plusDays(1);
        }

        return AttendanceTrendDto.builder()
                .batchCode(null) // if you want batchCode, resolve batchId->code earlier
                .points(points)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ExamDistributionDto getExamDistribution(String examCode) {
        // find exam by code
        Exam exam = examRepository.findByExamCode(examCode).orElseThrow(() -> new NotFoundException("Exam not found"));
        Integer totalMarks = exam.getTotalMarks() == null ? 100 : exam.getTotalMarks();
        // get scores
        List<BigDecimal> scores = examAttemptRepository.findScoresByExamId(exam.getId());
        if (scores == null) scores = Collections.emptyList();
        long totalAttempts = scores.size();

        // create buckets: divide into 10 equal ranges
        int buckets = 10;
        double bucketSize = (double) totalMarks / buckets;

        List<ExamDistributionBucketDto> bucketList = new ArrayList<>();
        for (int i = 0; i < buckets; i++) {
            double low = i * bucketSize;
            double high = (i + 1) * bucketSize;
            String label = String.format("%.0f-%.0f", Math.floor(low), Math.ceil(high));
            bucketList.add(ExamDistributionBucketDto.builder()
                    .bucketLabel(label)
                    .count(0L)
                    .percentage(BigDecimal.ZERO)
                    .build());
        }

        // count scores into buckets
        for (BigDecimal s : scores) {
            double val = s == null ? 0.0 : s.doubleValue();
            int idx = (int) Math.floor(val / bucketSize);
            if (idx < 0) idx = 0;
            if (idx >= buckets) idx = buckets - 1;
            ExamDistributionBucketDto b = bucketList.get(idx);
            b.setCount(b.getCount() + 1);
        }

        // calculate percentages
        for (ExamDistributionBucketDto b : bucketList) {
            long cnt = b.getCount();
            BigDecimal pct = totalAttempts == 0 ? BigDecimal.ZERO
                    : BigDecimal.valueOf(cnt * 100.0 / totalAttempts).setScale(2, java.math.RoundingMode.HALF_UP);
            b.setPercentage(pct);
        }

        return ExamDistributionDto.builder()
                .examCode(examCode)
                .totalMarks(totalMarks)
                .buckets(bucketList)
                .totalAttempts(totalAttempts)
                .build();
    }
}
