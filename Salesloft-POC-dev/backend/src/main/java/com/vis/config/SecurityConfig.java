package com.vis.config;

import com.vis.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> {})
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/login").permitAll()
                .requestMatchers("/api/v1/auth/signup").permitAll()
                .requestMatchers("/api/v1/auth/logout").authenticated()
                .requestMatchers("/api/v1/auth/me").authenticated()
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers("/api/v1/staff/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/v1/shifts/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/v1/rosters/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/v1/compliance/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/v1/reference-data/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/v1/export/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/v1/audit/**").hasRole("FACILITY_MANAGER")
            .requestMatchers("/api/v1/schedule/me").hasAnyRole("GROUND_STAFF", "FACILITY_MANAGER")
            .requestMatchers("/api/v1/shift-requests/**").hasAnyRole("GROUND_STAFF", "FACILITY_MANAGER")
                // Controllers mapped outside /api/v1/** - ensure authentication is required (and,
                // where the controller's @PreAuthorize is uniformly role-gated, coarse role gating too)
                .requestMatchers("/api/staff/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/reference-data/holidays/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/reference-data/labor-law-rules/**").authenticated()
                .requestMatchers("/api/rosters/**").authenticated()
                .requestMatchers("/api/app/rosters/**").authenticated()
                .requestMatchers("/api/audit/**").hasRole("FACILITY_MANAGER")
                .requestMatchers("/api/shifts/**").authenticated()
                .anyRequest().authenticated()
            )
            // Without an explicit entry point Spring Security falls back to Http403ForbiddenEntryPoint,
            // so an unauthenticated caller got 403 and could not be told apart from a caller who is
            // logged in but lacks the role. The frontend interceptor keys its /session-expired redirect
            // off 401, so it never fired.
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) ->
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required"))
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            ;

        return http.build();
    }
}
