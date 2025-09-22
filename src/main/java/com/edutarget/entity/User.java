package com.edutarget.entity;

import com.edutarget.enums.Role;
import com.edutarget.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_code", nullable = false, unique = true, length = 80)
    private String userCode;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(length = 200)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", length = 200)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role; // POWERUSER, ADMIN, STAFF

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status; // ACTIVE, SUSPENDED, INACTIVE

    @Column(name = "created_by")
    private Long createdBy;
    @Column(name = "created_by_code", length = 80)
    private String createdByCode;

    @Builder.Default
    @Column(name = "created_at")
    private Instant createdAt = Instant.now();
    @Column(name = "updated_at")
    private Instant updatedAt;
    @Column(name = "deleted_at")
    private Instant deletedAt;
}

