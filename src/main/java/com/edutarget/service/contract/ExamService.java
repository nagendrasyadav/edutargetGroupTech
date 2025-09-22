package com.edutarget.service.contract;

import com.edutarget.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExamService {
    ExamDto createExam(CreateExamRequest req, String actorCode, Long actorId);
    QuestionDto addQuestion(CreateQuestionRequest req, String actorCode, Long actorId);
    ExamDto getByExamCode(String examCode);
    Page<ExamDto> listExams(Pageable pageable);
    void publishExam(String examCode, String actorCode, Long actorId);
}
