package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.BatchDto;
import com.edutarget.dto.CreateBatchRequest;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.BatchService;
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
@RequestMapping("/api/v1/batches")
@RequiredArgsConstructor
public class BatchController {

    private static final Logger log = LoggerFactory.getLogger(BatchController.class);

    private final BatchService batchService;
    private final UserContextService userContextService;

    /**
     * Create batch - requires authentication.
     * RBAC example: disallow TEACHER from creating batches (adjust policy as required).
     */
    @PostMapping
    public ResponseEntity<ApiResponse> create(@Validated @RequestBody CreateBatchRequest req) {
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
        if ("TEACHER".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: TEACHER cannot create batches", null));
        }

        BatchDto created = batchService.create(req);
        log.info("Batch created by {}: {}", actor.getUserCode(), created.getBatchCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("SUCCESS", 201, "Batch created", created));
    }

    /**
     * Fetch batch by batchCode - public
     */
    @GetMapping("/{batchCode}")
    public ResponseEntity<ApiResponse> getByCode(@PathVariable String batchCode) {
        BatchDto res = batchService.getByCode(batchCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * Update batch - requires authentication
     */
    @PutMapping("/{batchCode}")
    public ResponseEntity<ApiResponse> update(@PathVariable String batchCode,
                                              @Validated @RequestBody CreateBatchRequest req) {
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
        if ("TEACHER".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: TEACHER cannot update batches", null));
        }

        BatchDto updated = batchService.update(batchCode, req);
        log.info("Batch updated by {}: {}", actor.getUserCode(), batchCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Batch updated", updated));
    }

    /**
     * Delete batch - requires authentication
     */
    @DeleteMapping("/{batchCode}")
    public ResponseEntity<ApiResponse> delete(@PathVariable String batchCode) {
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
        if ("TEACHER".equalsIgnoreCase(actorRole)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: TEACHER cannot delete batches", null));
        }

        batchService.delete(batchCode);
        log.info("Batch deleted by {}: {}", actor.getUserCode(), batchCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Batch deleted", null));
    }

    /**
     * List batches by course - public (pageable)
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<ApiResponse> listByCourse(
            @PathVariable Long courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<BatchDto> res = batchService.listByCourse(courseId, pageable);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Batches fetched", res));
    }
}
