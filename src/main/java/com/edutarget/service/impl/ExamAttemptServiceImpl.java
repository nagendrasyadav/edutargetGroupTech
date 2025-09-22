package com.edutarget.service.impl;

import com.edutarget.dto.*;
import com.edutarget.entity.*;
import com.edutarget.exception.ConflictException;
import com.edutarget.exception.NotFoundException;
import com.edutarget.repository.*;
import com.edutarget.service.contract.ExamAttemptService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamAttemptServiceImpl implements ExamAttemptService {

    private final ExamRepository examRepository;
    private final ExamAttemptRepository attemptRepository;
    private final ExamQuestionRepository questionRepository;
    private final ExamResultRepository resultRepository;
    private final UserContextService userContextService;

    private String actorCode() {
        return userContextService.getCurrentUser().map(User::getUserCode).orElse("SYSTEM");
    }
    private Long actorId() {
        return userContextService.getCurrentUser().map(User::getId).orElse(null);
    }

    @Override
    @Transactional
    public AttemptDto submitAttempt(Long examId, SubmitAttemptRequest req) {
        Exam exam = examRepository.findById(examId).orElseThrow(() -> new NotFoundException("Exam not found"));
        // Prevent duplicate attempt for same student for same exam (optional)
        Optional<ExamAttempt> existing = attemptRepository.findByExamIdAndStudentCode(examId, req.getStudentCode());
        if (existing.isPresent()) {
            throw new ConflictException("Student has already submitted attempt for this exam");
        }

        ExamAttempt a = ExamAttempt.builder()
                .examId(examId)
                .attemptCode("ATT-" + UUID.randomUUID().toString().replace("-", "").substring(0,12).toUpperCase())
                .studentCode(req.getStudentCode())
                .studentId(null) // optionally resolve from StudentRepository if available
                .submittedAt(Instant.now())
                .totalScore(BigDecimal.ZERO)
                .graded(false)
                .createdAt(Instant.now())
                .build();

        a = attemptRepository.save(a);

        // Optionally store answersJson in a separate table or external storage. For simplicity we ignore storing answers.
        return AttemptDto.builder()
                .attemptCode(a.getAttemptCode())
                .studentCode(a.getStudentCode())
                .submittedAt(a.getSubmittedAt())
                .totalScore(a.getTotalScore())
                .graded(a.getGraded())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AttemptDto getAttempt(String attemptCode) {
        ExamAttempt a = attemptRepository.findByAttemptCode(attemptCode).orElseThrow(() -> new NotFoundException("Attempt not found"));
        return AttemptDto.builder()
                .attemptCode(a.getAttemptCode())
                .studentCode(a.getStudentCode())
                .submittedAt(a.getSubmittedAt())
                .totalScore(a.getTotalScore())
                .graded(a.getGraded())
                .build();
    }

    @Override
    @Transactional
    public void gradeAttempt(GradeAttemptRequest req, String actorCode, Long actorId) {
        ExamAttempt attempt = attemptRepository.findById(req.getAttemptId()).orElseThrow(() -> new NotFoundException("Attempt not found"));
        // remove existing results for re-grade
        resultRepository.deleteByAttemptId(attempt.getId());

        // Validate question ids belong to exam
        List<Long> questionIds = req.getGrades().stream().map(GradeQuestionDto::getQuestionId).collect(Collectors.toList());
        List<ExamQuestion> questions = questionRepository.findByExamId(attempt.getExamId());
        Map<Long, ExamQuestion> qmap = questions.stream().collect(Collectors.toMap(ExamQuestion::getId, q -> q));
        for (GradeQuestionDto g : req.getGrades()) {
            if (!qmap.containsKey(g.getQuestionId())) {
                throw new ConflictException("Question does not belong to exam: " + g.getQuestionId());
            }
        }

        BigDecimal total = BigDecimal.ZERO;
        List<ExamResult> results = new ArrayList<>();
        for (GradeQuestionDto g : req.getGrades()) {
            BigDecimal awarded = g.getMarksAwarded();
            if (awarded == null) awarded = BigDecimal.ZERO;
            // clamp to maxMarks
            ExamQuestion q = qmap.get(g.getQuestionId());
            BigDecimal max = q.getMaxMarks() == null ? BigDecimal.ZERO : q.getMaxMarks();
            if (awarded.compareTo(max) > 0) {
                awarded = max;
            }
            ExamResult r = ExamResult.builder()
                    .attemptId(attempt.getId())
                    .questionId(g.getQuestionId())
                    .marksAwarded(awarded)
                    .remark(g.getRemark())
                    .createdAt(Instant.now())
                    .build();
            results.add(r);
            total = total.add(awarded);
        }

        resultRepository.saveAll(results);

        attempt.setTotalScore(total);
        attempt.setGraded(true);
        attempt.setUpdatedAt(Instant.now());
        attemptRepository.save(attempt);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ResultDto> getResultsForAttempt(Long attemptId) {
        List<ExamResult> list = resultRepository.findByAttemptId(attemptId);
        return list.stream().map(r -> ResultDto.builder()
                .id(r.getId())
                .questionId(r.getQuestionId())
                .marksAwarded(r.getMarksAwarded())
                .remark(r.getRemark())
                .createdAt(r.getCreatedAt())
                .build()).collect(Collectors.toList());
    }
}
