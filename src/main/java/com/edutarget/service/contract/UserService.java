package com.edutarget.service.contract;

import com.edutarget.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UserResponseDto createUser(UserCreateDto dto, String actorUserCode, Long actorUserId);

    AuthResponse authenticate(String username, String password);

    UserResponseDto getById(Long id);

    UserResponseDto getByUserCode(String userCode);

    Page<UserResponseDto> listUsers(String role, String status, Pageable pageable);

    UserResponseDto updateUser(Long id, UserUpdateDto dto, String actorUserCode, Long actorUserId);

    void changeStatus(Long id, boolean status, String actorUserCode, Long actorUserId);
}
