package com.sovereigncipher.controller;

import com.sovereigncipher.dto.ApiResponse;
import com.sovereigncipher.dto.LoginRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Authentication endpoints consumed by admin-login.html.
 *
 * POST /api/auth/login    → Authenticate and create a session
 * POST /api/auth/logout   → Invalidate the current session
 * GET  /api/auth/me       → Check if the current session is authenticated
 */
@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;

    /**
     * JSON login endpoint.
     *
     * The frontend sends:
     *   { "employeeId": "EMP-10042", "password": "...", "department": "..." }
     *
     * On success:  HTTP 200  + sets JSESSIONID cookie
     * On failure:  HTTP 401  + error message
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<Map<String, String>>> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest httpRequest) {

        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginRequest.employeeId(),
                    loginRequest.password()
                )
            );

            // Store the authentication in a new session (prevents session fixation)
            SecurityContext ctx = SecurityContextHolder.createEmptyContext();
            ctx.setAuthentication(authentication);
            SecurityContextHolder.setContext(ctx);

            HttpSession session = httpRequest.getSession(true);
            session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, ctx
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            log.info("Admin login success — employeeId={} department={}", loginRequest.employeeId(), loginRequest.department());

            return ResponseEntity.ok(ApiResponse.ok(
                Map.of(
                    "employeeId",  loginRequest.employeeId(),
                    "department",  loginRequest.department() != null ? loginRequest.department() : "",
                    "role",        userDetails.getAuthorities().iterator().next().getAuthority()
                ),
                "Authentication successful"
            ));

        } catch (BadCredentialsException ex) {
            log.warn("Failed login attempt — employeeId={}", loginRequest.employeeId());
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Invalid credentials. Access denied."));
        }
    }

    /**
     * Invalidate the current admin session.
     * The frontend calls this from the Logout button.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(ApiResponse.ok(null, "Logged out successfully"));
    }

    /**
     * Lightweight session check — called by admin-dashboard.html on page load.
     * Returns 200 if session is valid, 401 if not.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<Map<String, String>>> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Not authenticated"));
        }
        return ResponseEntity.ok(ApiResponse.ok(
            Map.of("employeeId", auth.getName(), "role", auth.getAuthorities().iterator().next().getAuthority())
        ));
    }
}
