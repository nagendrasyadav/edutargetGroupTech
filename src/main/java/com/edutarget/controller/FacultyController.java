package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.CreateFacultyRequest;
import com.edutarget.dto.FacultyDto;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.FacultyService;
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
@RequestMapping("/api/v1/faculty")
@RequiredArgsConstructor
public class FacultyController {

    private static final Logger log = LoggerFactory.getLogger(FacultyController.class);

    private final FacultyService facultyService;
    private final UserContextService userContextService;

    /**
     * Create faculty - requires authentication.
     * RBAC: only POWERUSER or ADMIN may create faculty (adjust policy as required).
     */
    @PostMapping
    public ResponseEntity<ApiResponse> create(@Validated @RequestBody CreateFacultyRequest req) {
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
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can create faculty", null));
        }

        FacultyDto created = facultyService.create(req);
        log.info("Faculty created by {}: {}", actor.getUserCode(), created.getFacultyCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("SUCCESS", 201, "Faculty created", created));
    }

    /**
     * Fetch faculty by facultyCode - public
     */
    @GetMapping("/{facultyCode}")
    public ResponseEntity<ApiResponse> getByCode(@PathVariable String facultyCode) {
        FacultyDto res = facultyService.getByCode(facultyCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * Update faculty - requires authentication.
     * RBAC: only POWERUSER or ADMIN may update faculty.
     */
    @PutMapping("/{facultyCode}")
    public ResponseEntity<ApiResponse> update(@PathVariable String facultyCode,
                                              @Validated @RequestBody CreateFacultyRequest req) {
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
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can update faculty", null));
        }

        FacultyDto updated = facultyService.update(facultyCode, req);
        log.info("Faculty updated by {}: {}", actor.getUserCode(), facultyCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Faculty updated", updated));
    }

    /**
     * Delete faculty - requires authentication.
     * RBAC: only POWERUSER or ADMIN may delete faculty.
     */
    @DeleteMapping("/{facultyCode}")
    public ResponseEntity<ApiResponse> delete(@PathVariable String facultyCode) {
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
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can delete faculty", null));
        }

        facultyService.delete(facultyCode);
        log.info("Faculty deleted by {}: {}", actor.getUserCode(), facultyCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Faculty deleted", null));
    }
}
