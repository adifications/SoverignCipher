package com.sovereigncipher.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Spring Security configuration for Sovereign Cipher.
 *
 * Strategy: Session-based authentication (no JWT needed — same-origin
 * HTML pages served by Spring Boot itself use the JSESSIONID cookie).
 *
 * Public routes:   /api/reports  (POST, GET)  — anyone can submit / track
 * Secured routes:  /api/admin/** — ROLE_ADMIN only
 * Auth routes:     /api/auth/**  — public (login / logout / me)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${app.admin.employee-id}")
    private String adminEmployeeId;

    @Value("${app.admin.password}")
    private String adminPassword;

    // ── Password Encoder ─────────────────────────────────────────────

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ── In-Memory Admin User ─────────────────────────────────────────

    /**
     * Single admin user loaded from application.properties.
     * The username is the employeeId field from admin-login.html.
     *
     * To switch to DB-backed users: replace this bean with a
     * JpaUserDetailsService and wire your AdminUser entity/repo.
     */
    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {
        UserDetails admin = User.builder()
            .username(adminEmployeeId)
            .password(encoder.encode(adminPassword))
            .roles("ADMIN")
            .build();
        return new InMemoryUserDetailsManager(admin);
    }

    // ── Authentication Manager ───────────────────────────────────────

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }

    // ── HTTP Security Filter Chain ───────────────────────────────────

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ── CSRF ──────────────────────────────────────────────────
            // Disabled for REST API: we use stateless JSON fetch() calls
            // with session cookies (same-origin). For production with a
            // separate frontend domain, enable CSRF with CookieCsrfTokenRepository.
            .csrf(AbstractHttpConfigurer::disable)

            // ── CORS ──────────────────────────────────────────────────
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ── Session Management ────────────────────────────────────
            // IF_REQUIRED: session created only when Spring Security needs one.
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                       .maximumSessions(5)          // max concurrent admin sessions
            )

            // ── Authorization Rules ───────────────────────────────────
            .authorizeHttpRequests(auth -> auth
                // Static frontend files — always public
                .requestMatchers(
                    "/", "/index.html", "/reporter.html",
                    "/admin-login.html", "/admin-dashboard.html",
                    "/favicon.ico", "/css/**", "/js/**", "/images/**"
                ).permitAll()

                // H2 console — dev only (remove in production)
                .requestMatchers("/h2-console/**").permitAll()

                // Public API: submit and track reports
                .requestMatchers(HttpMethod.POST, "/api/reports").permitAll()
                .requestMatchers(HttpMethod.GET,  "/api/reports/**").permitAll()

                // Auth endpoints: login, logout, session check
                .requestMatchers("/api/auth/**").permitAll()

                // Everything else under /api/admin requires ROLE_ADMIN
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                // Deny everything else not explicitly listed
                .anyRequest().authenticated()
            )

            // ── Custom 401 response (JSON instead of redirect) ────────
            // Prevents Spring from redirecting fetch() calls to a login page.
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )

            // ── H2 Console frame embedding (dev only) ─────────────────
            .headers(headers ->
                headers.frameOptions(frame -> frame.sameOrigin())
            );

        return http.build();
    }

    // ── CORS Configuration ───────────────────────────────────────────

    /**
     * Permits same-origin requests (HTML files served from the same
     * Spring Boot instance). If the frontend is hosted separately
     * (e.g. Vercel / Netlify), add its origin to allowedOrigins.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of(
            "http://localhost:*",   // local dev
            "http://127.0.0.1:*"   // local dev
            // Add production frontend origin here when deploying:
            // "https://your-frontend-domain.com"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true); // required for session cookies
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        return source;
    }
}
