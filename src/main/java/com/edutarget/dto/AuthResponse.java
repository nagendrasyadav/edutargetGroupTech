package com.edutarget.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String token;
    private Long expiresAt;
    private UserResponseDto user;
}
