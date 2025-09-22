package com.edutarget.config;

import com.edutarget.security.JwtAuthFilter;
import com.edutarget.security.JwtTokenProvider;
import com.edutarget.service.contract.TokenBlacklistService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Modern SecurityConfig for Spring Security 6 / Spring Boot 3.
 * - Uses DaoAuthenticationProvider(UserDetailsService) constructor (no deprecation).
 * - Registers JWT filter before UsernamePasswordAuthenticationFilter.
 * - Stateless session management for REST APIs.
 */
@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    private final JwtTokenProvider jwtTokenProvider;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserDetailsService customUserDetailsService; // your CustomUserDetailsService implements UserDetailsService

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Recommended: construct DaoAuthenticationProvider with UserDetailsService to avoid deprecated no-arg ctor.
     * Spring will inject the customUserDetailsService and passwordEncoder beans automatically.
     */
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(UserDetailsService userDetailsService,
                                                               PasswordEncoder passwordEncoder) {
        // Use the constructor that accepts UserDetailsService
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Expose AuthenticationManager (useful for login controller).
     * This will pick up configured AuthenticationProviders (including the DaoAuthenticationProvider bean above).
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public JwtAuthFilter jwtAuthFilter() {
        return new JwtAuthFilter(jwtTokenProvider, tokenBlacklistService);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   DaoAuthenticationProvider daoAuthenticationProvider) throws Exception {

        // disable CSRF for stateless REST APIs
        http.csrf(csrf -> csrf.disable());

        // CORS (configure CorsConfigurationSource separately if needed)
        http.cors(cors -> {});

        // stateless
        http.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        // authorization rules
        http.authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                .anyRequest().authenticated()
        );

        // register provider
        http.authenticationProvider(daoAuthenticationProvider);

        // add JWT filter before UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthFilter(), UsernamePasswordAuthenticationFilter.class);

        // httpBasic kept to allow curl/postman if needed; remove if not desired
        http.httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
