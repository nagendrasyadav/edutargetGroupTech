package com.edutarget.service.contract;

import com.edutarget.enums.Role;
import com.edutarget.entity.User;

import java.util.Optional;

public interface UserContextService {
    Optional<User> getCurrentUser();

    default Long getCurrentUserId() {
        return getCurrentUser().map(User::getId).orElse(null);
    }

    default String getCurrentUserCode() {
        return getCurrentUser().map(User::getUserCode).orElse(null);
    }

    default Role getCurrentUserRole() {
        return getCurrentUser().map(User::getRole).orElse(null);
    }

    default boolean isPowerUser() {
        return  getCurrentUserRole() == Role.POWERUSER;
    }

    default boolean isAdmin() {
        return getCurrentUserRole() == Role.ADMIN;
    }

    default boolean isStaff() {
        return getCurrentUserRole() == Role.STAFF;
    }

    default boolean isTeacher() {
        return getCurrentUserRole() == Role.TEACHER;
    }
}
