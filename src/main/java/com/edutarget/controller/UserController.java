package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.*;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.UserInactiveException;
import com.edutarget.service.contract.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;
    private final UserContextService userContextService;

    @PostMapping
    public ResponseEntity<ApiResponse> create(@Validated @RequestBody UserCreateDto dto) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        String actorRole = actor.getRole().name();
        if(actor.getStatus().equals(UserStatus.SUSPENDED)){
            throw new UserInactiveException("Your User ID is not active,Please contact Admin");
        }
        // RBAC rules
        if (!"POWERUSER".equalsIgnoreCase(actorRole)) {
            // non-powerusers cannot create Admin or PowerUser
            if ("ADMIN".equalsIgnoreCase(dto.getRole()) || "POWERUSER".equalsIgnoreCase(dto.getRole())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse("FAILURE", 403, "Forbidden: Only PowerUser can create Admin or PowerUser", null));
            }
        }
        if ("ADMIN".equalsIgnoreCase(actorRole)) {
            if (!"STAFF".equalsIgnoreCase(dto.getRole())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ApiResponse("FAILURE", 403, "Forbidden: Admin can only create STAFF", null));
            }
        }

        UserResponseDto created = userService.createUser(dto, actor.getUserCode(), actor.getId());
        log.info("User created by {}: {}", actor.getUserCode(), created.getUserCode());
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse("SUCCESS", 201, "User created", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Long id) {
        UserResponseDto res = userService.getById(id);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> list(@RequestParam(required = false) String role,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        Page<UserResponseDto> res = userService.listUsers(role, status, PageRequest.of(page, size));
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "OK", res));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(@PathVariable Long id, @Validated @RequestBody UserUpdateDto dto) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();

        UserResponseDto updated = userService.updateUser(id, dto, actor.getUserCode(), actor.getId());
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "User updated", updated));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse> changeStatus(@PathVariable Long id, @RequestParam Boolean status) {
        Optional<User> actorOpt = userContextService.getCurrentUser();
        if (actorOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse("FAILURE", 401, "Unauthenticated", null));
        }
        User actor = actorOpt.get();
        userService.changeStatus(id, status, actor.getUserCode(), actor.getId());
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Status updated", null));
    }
}
