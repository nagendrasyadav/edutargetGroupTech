package com.edutarget.repository;

import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByUserCode(String userCode);
    Page<User> findByRole(String role, Pageable pageable);
    Page<User> findByStatus(UserStatus status, Pageable pageable);
    boolean existsByUsername(String username);
    Page<User> findByRoleAndStatus(String role, UserStatus status, Pageable pageable);

    boolean existsByEmail(String email);
}
