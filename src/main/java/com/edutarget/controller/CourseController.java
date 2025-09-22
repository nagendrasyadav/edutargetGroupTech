package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.CourseDto;
import com.edutarget.dto.CreateCourseRequest;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.CourseService;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    private final CourseService courseService;
    private final UserContextService userContextService;

    /**
     * Create course - requires authentication.
     * RBAC: only POWERUSER or ADMIN may create courses.
     */
    @PostMapping
    public ResponseEntity<ApiResponse> create(@Validated @RequestBody CreateCourseRequest req) {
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
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can create courses", null));
        }

        CourseDto created = courseService.create(req);
        log.info("Course created by {}: {}", actor.getUserCode(), created.getCourseCode());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse("SUCCESS", 201, "Course created", created));
    }

    /**
     * Fetch course by courseCode - public
     */
    @GetMapping("/{courseCode}")
    public ResponseEntity<ApiResponse> getByCode(@PathVariable String courseCode) {
        CourseDto res = courseService.getByCode(courseCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    /**
     * List courses (pageable) - public
     */
    @GetMapping
    public ResponseEntity<ApiResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<CourseDto> res = courseService.list(pageable);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Courses fetched", res));
    }

    /**
     * Update course - requires authentication.
     * RBAC: only POWERUSER or ADMIN may update courses.
     */
    @PutMapping("/{courseCode}")
    public ResponseEntity<ApiResponse> update(@PathVariable String courseCode,
                                              @Validated @RequestBody CreateCourseRequest req) {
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
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can update courses", null));
        }

        CourseDto updated = courseService.update(courseCode, req);
        log.info("Course updated by {}: {}", actor.getUserCode(), courseCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Course updated", updated));
    }

    /**
     * Delete course - requires authentication.
     * RBAC: only POWERUSER or ADMIN may delete courses.
     */
    @DeleteMapping("/{courseCode}")
    public ResponseEntity<ApiResponse> delete(@PathVariable String courseCode) {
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
                    .body(new ApiResponse("FAILURE", 403, "Forbidden: Only POWERUSER or ADMIN can delete courses", null));
        }

        courseService.delete(courseCode);
        log.info("Course deleted by {}: {}", actor.getUserCode(), courseCode);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Course deleted", null));
    }
}
