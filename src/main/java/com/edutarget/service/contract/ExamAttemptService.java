package com.edutarget.service.contract;

import com.edutarget.dto.*;

import java.util.List;

public interface ExamAttemptService {
    AttemptDto submitAttempt(Long examId, SubmitAttemptRequest req);
    AttemptDto getAttempt(String attemptCode);
    void gradeAttempt(GradeAttemptRequest req, String actorCode, Long actorId);
    List<ResultDto> getResultsForAttempt(Long attemptId);
}
