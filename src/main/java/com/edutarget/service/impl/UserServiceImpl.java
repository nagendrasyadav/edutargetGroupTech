package com.edutarget.service.impl;

import com.edutarget.dto.*;
import com.edutarget.enums.Role;
import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.exception.*;
import com.edutarget.mapper.UserMapper;
import com.edutarget.repository.UserRepository;
import com.edutarget.service.contract.*;
import com.edutarget.security.JwtTokenProvider;
import com.edutarget.util.NameFormatter;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final SequenceGeneratorService seqGenerator;
    private final UserMapper mapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final JwtTokenProvider jwtTokenProvider;
    private final AuditService auditService;

    private static final String USER_SEQ_PREFIX = "USER_SEQ_";

    @Override
    @Transactional
    public UserResponseDto createUser(UserCreateDto dto, String actorUserCode, Long actorUserId) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new ConflictException("Username already exists");
        }
        if (dto.getEmail() != null && userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        String formattedFullName;
        try {
            formattedFullName = NameFormatter.formatFullName(dto.getFullName());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(ex.getMessage());
        }
        validateUser(dto.getRole());

        String year = String.valueOf(Instant.now().atZone(java.time.ZoneId.of("Asia/Kolkata")).getYear());
        String seqName = USER_SEQ_PREFIX + year;

        long seq = seqGenerator.nextVal(seqName);
        String userCode = String.format("ETUSER%s00%d", year, seq);

        User user = User.builder()
                .userCode(userCode)
                // .username(dto.getUsername())
                .username(userCode)
                .email(dto.getEmail())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .fullName(formattedFullName)
                .role(Role.valueOf(dto.getRole().toUpperCase()))
                .status(UserStatus.ACTIVE)
                .createdBy(actorUserId)
                .createdByCode(actorUserCode)
                .createdAt(Instant.now())
                .build();

        User saved = userRepository.save(user);
        log.info("User created: userCode={}, username={}", saved.getUserCode(), saved.getUsername());

        auditService.logCreate(actorUserId, actorUserCode, "STAFF", saved.getId(), saved.getUserCode(), null, saved);
        return mapper.toDto(saved);
    }

    @Override
    public AuthResponse authenticate(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ForbiddenException("User is not ACTIVE");
        }

        String token = jwtTokenProvider.createToken(user.getUsername(), user.getRole().name());
        long expiresAt = Instant.now().plusSeconds(jwtTokenProvider.getValidityInSeconds()).toEpochMilli();

        auditService.logAction(user.getId(), user.getUserCode(), "LOGIN", "STAFF", user.getId(), user.getUserCode(), null, null);

        return AuthResponse.builder()
                .token(token)
                .expiresAt(expiresAt)
                .user(mapper.toDto(user))
                .build();
    }

    @Override
    public UserResponseDto getById(Long id) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        return mapper.toDto(u);
    }

    @Override
    public UserResponseDto getByUserCode(String userCode) {
        User u = userRepository.findByUserCode(userCode).orElseThrow(() -> new NotFoundException("User not found"));
        return mapper.toDto(u);
    }

    @Override
    public Page<UserResponseDto> listUsers(String role, String status, Pageable pageable) {
        Page<User> page;

        if (role != null && status != null) {
            // If you want to support filtering by both role + status:
            UserStatus enumStatus = UserStatus.valueOf(status.toUpperCase());
            page = userRepository.findByRoleAndStatus(role, enumStatus, pageable);
        } else if (role != null) {
            page = userRepository.findByRole(role, pageable);
        } else if (status != null) {
            UserStatus enumStatus = UserStatus.valueOf(status.toUpperCase());
            page = userRepository.findByStatus(enumStatus, pageable);
        } else {
            page = userRepository.findAll(pageable);
        }

        return page.map(mapper::toDto);
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserUpdateDto dto, String actorUserCode, Long actorUserId) {
        User u = userRepository.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        User before = User.builder().id(u.getId()).userCode(u.getUserCode()).username(u.getUsername()).role(u.getRole()).status(u.getStatus()).build();

        if (dto.getEmail() != null && !dto.getEmail().isBlank() && !dto.getEmail().equalsIgnoreCase(u.getEmail())) {
            String normalizedEmail = dto.getEmail().trim();
            if (userRepository.existsByEmail(normalizedEmail)) {
                throw new ConflictException("Email already exists: " + normalizedEmail);
            }
            u.setEmail(normalizedEmail);
        }

        if (dto.getFullName() != null) {
            String formattedFullName;
            try {
                formattedFullName = NameFormatter.formatFullName(dto.getFullName());
            } catch (IllegalArgumentException ex) {
                throw new BadRequestException(ex.getMessage());
            }
            u.setFullName(formattedFullName);
        }

        if (dto.getRole() != null) {
            u.setRole(Role.valueOf(dto.getRole().toUpperCase()));
        }
        if (dto.getStatus() != null) {
            u.setStatus(dto.getStatus());
        }
        u.setUpdatedAt(Instant.now());

        User saved = userRepository.save(u);
        auditService.logUpdate(actorUserId, actorUserCode, "STAFF", saved.getId(), saved.getUserCode(), before, saved);
        log.info("User updated: userCode={}", saved.getUserCode());
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void changeStatus(Long id, boolean status, String actorUserCode, Long actorUserId) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        UserStatus before = u.getStatus();   // ✅ Enum
        //UserStatus newStatus = UserStatus.valueOf(status.toUpperCase());
        if ((status && before == UserStatus.ACTIVE) ||
                (!status && before == UserStatus.SUSPENDED)) {

            String msg = status
                    ? "User " + u.getId() + " is already active"
                    : "User " + u.getId() + " is already inactive";
            throw new InvalidOperationException(msg);
        }
        UserStatus newStatus = status ? UserStatus.ACTIVE : UserStatus.SUSPENDED;
        u.setStatus(newStatus);
        u.setUpdatedAt(Instant.now());

        User saved = userRepository.save(u);

        auditService.logUpdate(actorUserId, actorUserCode,
                "STAFF", saved.getId(), saved.getUserCode(),
                before, newStatus);

        log.info("User status changed: userCode={} {} -> {}",
                saved.getUserCode(), before, newStatus);
    }

    private static void validateUser(String request) {
        Role role;
        try {
            role = Role.valueOf(request.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidRoleException("Invalid role: " + request +
                    ". Allowed values are: " + Arrays.toString(Role.values()));
        }
    }

}
