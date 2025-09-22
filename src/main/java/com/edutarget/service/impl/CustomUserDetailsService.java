package com.edutarget.service.impl;

import com.edutarget.entity.User;
import com.edutarget.enums.UserStatus;
import com.edutarget.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private static final Logger log = LoggerFactory.getLogger(CustomUserDetailsService.class);

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User u = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        // Check status (assuming User.status is enum UserStatus)
        UserStatus status = u.getStatus();
        if (status != null && status != UserStatus.ACTIVE) {
            log.warn("Attempt to authenticate non-active user: {} status={}", username, status);
            throw new DisabledException("User is not ACTIVE");
        }

        String role = (u.getRole() == null) ? "STAFF" : u.getRole().name();
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));

        return org.springframework.security.core.userdetails.User.builder()
                .username(u.getUsername())
                .password(u.getPasswordHash())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
