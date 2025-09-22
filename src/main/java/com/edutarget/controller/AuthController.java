package com.edutarget.controller;

import com.edutarget.api.ApiResponse;
import com.edutarget.dto.*;
import com.edutarget.security.JwtTokenProvider;
import com.edutarget.service.contract.TokenBlacklistService;
import com.edutarget.service.contract.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Validated @RequestBody AuthRequest req) {
        AuthResponse res = userService.authenticate(req.getUsername(), req.getPassword());
        log.info("User logged in: {}", req.getUsername());
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Login successful", res));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("FAILURE", 400, "Authorization header missing", null));
        }
        String token = header.substring(7);
        if (!jwtTokenProvider.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse("FAILURE", 400, "Invalid token", null));
        }
        long expiresAt = jwtTokenProvider.getExpiryEpochMilli(token);
        tokenBlacklistService.blacklist(token, expiresAt);
        log.info("Token blacklisted (logout) until {}", expiresAt);
        return ResponseEntity.ok(new ApiResponse("SUCCESS", 200, "Logged out", null));
    }
}
