package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.CreateSubjectRequest;
import com.edutarget.dto.SubjectDto;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.SubjectService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
public class SubjectController {

    private static final Logger log = LoggerFactory.getLogger(SubjectController.class);

    private final SubjectService subjectService;
    private final UserContextService userContextService;

    /**
     * Create subject - requires authentication.
     * RBAC: only POWERUSER or ADMIN may create subjects.
     */
    @PostMapping
    public ResponseEntity<ApiResponse> create(@Validated @RequestBody CreateSubjectRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        String actorRole = actor.getRole().name();
        if (!"POWERUSER".equalsIgnoreCase(actorRole) && !"ADMIN".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can create subjects", null));
        }

        SubjectDto created = subjectService.create(req);
        log.info("Subject created by {}: {}", actor.getUserCode(), created.getSubjectCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("SUCCESS", 201, "Subject created", created));
    }

    /**
     * Fetch subject by subjectCode - public
     */
    @GetMapping("/{subjectCode}")
    public ResponseEntity<ApiResponse> getByCode(@PathVariable String subjectCode) {
        SubjectDto res = subjectService.getByCode(subjectCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * Update subject - requires authentication.
     * RBAC: only POWERUSER or ADMIN may update subjects.
     */
    @PutMapping("/{subjectCode}")
    public ResponseEntity<ApiResponse> update(@PathVariable String subjectCode,
                                              @Validated @RequestBody CreateSubjectRequest req) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        String actorRole = actor.getRole().name();
        if (!"POWERUSER".equalsIgnoreCase(actorRole) && !"ADMIN".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can update subjects", null));
        }

        SubjectDto updated = subjectService.update(subjectCode, req);
        log.info("Subject updated by {}: {}", actor.getUserCode(), subjectCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Subject updated", updated));
    }

    /**
     * Delete subject - requires authentication.
     * RBAC: only POWERUSER or ADMIN may delete subjects.
     */
    @DeleteMapping("/{subjectCode}")
    public ResponseEntity<ApiResponse> delete(@PathVariable String subjectCode) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        if (actor.getStatus().equals(UserStatus.SUSPENDED)) {
            throw new UserInactiveException("Your User ID is not active, please contact Admin");
        }

        String actorRole = actor.getRole().name();
        if (!"POWERUSER".equalsIgnoreCase(actorRole) && !"ADMIN".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can delete subjects", null));
        }

        subjectService.delete(subjectCode);
        log.info("Subject deleted by {}: {}", actor.getUserCode(), subjectCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Subject deleted", null));
    }
}
