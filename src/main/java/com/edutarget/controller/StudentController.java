package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.CreateStudentRequest;
import com.edutarget.dto.StudentDto;
import com.edutarget.dto.UpdateStudentRequest;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.StudentService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    private final StudentService studentService;
    private final UserContextService userContextService;

    /**
     * Create student - requires authentication.
     * Example RBAC: disallow TEACHER from creating students (adjust as needed).
     */
    @PostMapping
    public ResponseEntity<ApiResponse> create(@Validated @RequestBody CreateStudentRequest dto) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }

        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        // Example RBAC: Teachers are not allowed to create new students
        String actorRole = actor.getRole().name();
        if ("TEACHER".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: TEACHER cannot create students", null));
        }

        StudentDto created = studentService.create(dto, actor.getUserCode(), actor.getId()); // studentService.create uses UserContextService internally to set createdBy
        log.info("Student created by {}: {}", actor.getUserCode(), created.getStudentCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("SUCCESS", 201, "Student created", created));
    }

    /**
     * Get student by internal id (Long)
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Long id) {
        StudentDto res = studentService.getById(id);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * Get student by studentCode (legacy behavior)
     */
    @GetMapping("/code/{studentCode}")
    public ResponseEntity<ApiResponse> getByCode(@PathVariable String studentCode) {
        StudentDto res = studentService.getByCode(studentCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * List students with optional filters and pagination
     */
    @GetMapping
    public ResponseEntity<ApiResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String courseCode,
            @RequestParam(required = false) String academicYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StudentDto> res;
        if (q != null && !q.isBlank()) {
            res = studentService.search(q, pageable);
        } else if (courseCode != null && academicYear != null) {
            res = studentService.listByCourseAndYear(courseCode, academicYear, pageable);
        } else {
            res = studentService.search("", pageable);
        }
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * Update student by id (keeps service layer consistent by mapping id -> studentCode -> update(studentCode, dto))
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id, @Validated @RequestBody UpdateStudentRequest dto) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        // fetch existing to map id -> studentCode
        StudentDto existing = studentService.getById(id);
        StudentDto updated = studentService.update(existing.getStudentCode(), dto,actor.getUserCode(), actor.getId());

        log.info("Student updated by {}: {}", actor.getUserCode(), existing.getStudentCode());
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Student updated", updated));
    }

    /**
     * Change status of student (active/inactive) — requires a boolean param
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse> changeStatus(@PathVariable Long id, @RequestParam(required = false) Boolean status) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        if (status == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse("FAILURE", 400, "Status parameter is required (true or false)", null));
        }

        // Map id -> studentCode, then call service.delete/update status (implement service.changeStatus if you have)
        StudentDto existing = studentService.getById(id);
        // studentService should expose a method to change status by studentCode; if not, you can fetch and call update
        studentService.changeStatus(existing.getStudentCode(), status, actor.getUserCode(), actor.getId());

        log.info("Student status changed by {}: {} -> {}", actor.getUserCode(), existing.getStudentCode(), status);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Status updated", null));
    }

    /**
     * Delete student by id (soft or hard depending on service impl)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        StudentDto existing = studentService.getById(id);
        studentService.delete(existing.getStudentCode(),actor.getUserCode(), actor.getId());

        log.info("Student deleted by {}: {}", actor.getUserCode(), existing.getStudentCode());
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Student deleted", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StudentDto> result = studentService.search(q, pageable);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Search results", result));
    }

    /**
     * 🔹 List students by courseCode and academicYear.
     */
    @GetMapping("/course/{courseCode}/year/{academicYear}")
    public ResponseEntity<ApiResponse> listByCourseAndYear(
            @PathVariable String courseCode,
            @PathVariable String academicYear,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = "asc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<StudentDto> result = studentService.listByCourseAndYear(courseCode, academicYear, pageable);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Students fetched", result));
    }

}
