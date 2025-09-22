package com.edutarget.service.impl;

import com.edutarget.entity.User;
import com.edutarget.repository.UserRepository;
import com.edutarget.service.contract.UserContextService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserContextServiceImpl implements UserContextService {
    private static final Logger log = LoggerFactory.getLogger(UserContextServiceImpl.class);
    private final UserRepository userRepository;
    private static final ThreadLocal<Optional<User>> USER_CACHE = new ThreadLocal<>();

    @Override
    public Optional<User> getCurrentUser() {
        Optional<User> cached = USER_CACHE.get();
        if (cached != null) return cached;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            USER_CACHE.set(Optional.empty());
            return Optional.empty();
        }

        Object principal = auth.getPrincipal();
        String username;
        if (principal instanceof String) username = (String) principal;
        else username = principal.toString();

        Optional<User> user = userRepository.findByUsername(username);
        USER_CACHE.set(user);
        return user;
    }

    public static void clear() {
        USER_CACHE.remove();
    }
}
