package com.edutarget.dto;

import com.edutarget.enums.UserStatus;
import lombok.Data;

@Data
public class UserUpdateDto {
    private String email;
    private String fullName;
    private String role;
    private UserStatus status; // ACTIVE, SUSPENDED, INACTIVE
}
