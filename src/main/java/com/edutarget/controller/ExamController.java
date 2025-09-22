package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.*;
import com.edutarget.entity.User;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.ExamAttemptService;
import com.edutarget.service.contract.ExamService;
import com.edutarget.service.contract.UserContextService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/exams")
@RequiredArgsConstructor
public class ExamController {

    private static final Logger log = LoggerFactory.getLogger(ExamController.class);

    private final ExamService examService;
    private final ExamAttemptService attemptService;
    private final UserContextService userContextService;

    @PostMapping
    public ResponseEntity<ApiResponse> createExam(@Valid @RequestBody CreateExamRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE",401,"Unauthenticated",null));
        User actor = actorOpt.get();
        if (actor.getStatus() != null && actor.getStatus().name().equalsIgnoreCase("SUSPENDED")) throw new UserInactiveException("Inactive");

        ExamDto created = examService.createExam(req, actor.getUserCode(), actor.getId());
        log.info("Exam created by {}: {}", actor.getUserCode(), created.getExamCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("SUCCESS",201,"Exam created", created));
    }

    @PostMapping("/questions")
    public ResponseEntity<ApiResponse> addQuestion(@Valid @RequestBody CreateQuestionRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE",401,"Unauthenticated",null));
        User actor = actorOpt.get();
        QuestionDto dto = examService.addQuestion(req, actor.getUserCode(), actor.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("SUCCESS",201,"Question added", dto));
    }

    @GetMapping("/{examCode}")
    public ResponseEntity<ApiResponse> getExam(@PathVariable String examCode) {
        ExamDto dto = examService.getByExamCode(examCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"OK", dto));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> listExams(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        Page<ExamDto> p = examService.listExams(PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Exams", p));
    }

    @PostMapping("/{examId}/attempts")
    public ResponseEntity<ApiResponse> submitAttempt(@PathVariable Long examId, @Valid @RequestBody SubmitAttemptRequest req) {
        AttemptDto dto = attemptService.submitAttempt(examId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("SUCCESS",201,"Attempt submitted", dto));
    }

    @GetMapping("/attempt/{attemptCode}")
    public ResponseEntity<ApiResponse> getAttempt(@PathVariable String attemptCode) {
        AttemptDto dto = attemptService.getAttempt(attemptCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Attempt", dto));
    }

    @PostMapping("/attempts/grade")
    public ResponseEntity<ApiResponse> gradeAttempt(@Valid @RequestBody GradeAttemptRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE",401,"Unauthenticated",null));
        User actor = actorOpt.get();
        attemptService.gradeAttempt(req, actor.getUserCode(), actor.getId());
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Attempt graded", null));
    }

    @GetMapping("/attempts/{attemptId}/results")
    public ResponseEntity<ApiResponse> getResults(@PathVariable Long attemptId) {
        List<ResultDto> res = attemptService.getResultsForAttempt(attemptId);
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Results", res));
    }

    @PutMapping("/{examCode}/publish")
    public ResponseEntity<ApiResponse> publish(@PathVariable String examCode) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE",401,"Unauthenticated",null));
        User actor = actorOpt.get();
        examService.publishExam(examCode, actor.getUserCode(), actor.getId());
        return ResponseEntity.ok(new ApiResponse("SUCCESS",200,"Exam published", null));
    }
}
