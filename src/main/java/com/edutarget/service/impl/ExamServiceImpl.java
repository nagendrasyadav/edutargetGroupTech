package com.edutarget.service.impl;

import com.edutarget.dto.*;
import com.edutarget.entity.Exam;
import com.edutarget.entity.ExamQuestion;
import com.edutarget.entity.User;
import com.edutarget.exception.NotFoundException;
import com.edutarget.repository.ExamQuestionRepository;
import com.edutarget.repository.ExamRepository;
import com.edutarget.service.contract.ExamService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final ExamQuestionRepository questionRepository;
    private final UserContextService userContextService;

    private String actorCode() {
        return userContextService.getCurrentUser().map(User::getUserCode).orElse("SYSTEM");
    }
    private Long actorId() {
        return userContextService.getCurrentUser().map(User::getId).orElse(null);
    }

    @Override
    @Transactional
    public ExamDto createExam(CreateExamRequest req, String actorCode, Long actorId) {
        Exam e = Exam.builder()
                .examCode("EXAM-" + UUID.randomUUID().toString().replace("-", "").substring(0,12).toUpperCase())
                .name(req.getName())
                .description(req.getDescription())
                .courseId(req.getCourseId())
                .batchId(req.getBatchId())
                .totalMarks(req.getTotalMarks())
                .passingMarks(req.getPassingMarks())
                .examDate(req.getExamDate())
                .durationMinutes(req.getDurationMinutes())
                .published(false)
                .createdBy(actorId)
                .createdByCode(actorCode)
                .build();
        e = examRepository.save(e);
        return toDto(e);
    }

    @Override
    @Transactional
    public QuestionDto addQuestion(CreateQuestionRequest req, String actorCode, Long actorId) {
        // ensure exam exists
        Exam exam = examRepository.findById(req.getExamId()).orElseThrow(() -> new NotFoundException("Exam not found"));
        ExamQuestion q = ExamQuestion.builder()
                .examId(req.getExamId())
                .questionText(req.getQuestionText())
                .maxMarks(req.getMaxMarks())
                .questionType(req.getQuestionType())
                .metadata(req.getMetadata())
                .build();
        q = questionRepository.save(q);
        return QuestionDto.builder()
                .id(q.getId())
                .examId(q.getExamId())
                .questionText(q.getQuestionText())
                .maxMarks(q.getMaxMarks())
                .questionType(q.getQuestionType())
                .metadata(q.getMetadata())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ExamDto getByExamCode(String examCode) {
        Exam e = examRepository.findByExamCode(examCode).orElseThrow(() -> new NotFoundException("Exam not found"));
        return toDto(e);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExamDto> listExams(Pageable pageable) {
        return examRepository.findAll(pageable).map(this::toDto);
    }

    @Override
    @Transactional
    public void publishExam(String examCode, String actorCode, Long actorId) {
        Exam e = examRepository.findByExamCode(examCode).orElseThrow(() -> new NotFoundException("Exam not found"));
        e.setPublished(true);
        e.setUpdatedAt(Instant.now());
        examRepository.save(e);
    }

    private ExamDto toDto(Exam e) {
        return ExamDto.builder()
                .examCode(e.getExamCode())
                .name(e.getName())
                .description(e.getDescription())
                .courseId(e.getCourseId())
                .batchId(e.getBatchId())
                .totalMarks(e.getTotalMarks())
                .passingMarks(e.getPassingMarks())
                .examDate(e.getExamDate())
                .durationMinutes(e.getDurationMinutes())
                .published(Boolean.TRUE.equals(e.getPublished()))
                .createdAt(e.getCreatedAt())
                .build();
    }
}
