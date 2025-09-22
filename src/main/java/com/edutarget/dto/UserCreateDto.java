package com.edutarget.dto;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class UserCreateDto {
    private String username;
    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;
    @Email(message = "Invalid email format")
    private String email;
    private String fullName;
    @NotBlank(message = "Role is required")
    @NotBlank
    private String role; // POWERUSER, ADMIN, STAFF
}
