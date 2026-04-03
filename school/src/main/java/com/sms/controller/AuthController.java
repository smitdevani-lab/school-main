package com.sms.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sms.dto.LogOutRequest;
import com.sms.dto.LoginRequest;
import com.sms.dto.LogoutResponse;
import com.sms.service.impl.RedisTokenBlacklistService;
import com.sms.util.JwtUtil;
import com.sms.util.TenantContext;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final RedisTokenBlacklistService blacklistService;

    @PostMapping("/login")
    public Map<String, String> login(
            @RequestHeader(value = "X-Tenant-ID", required = false) String tenantId,
            @Valid @RequestBody LoginRequest request) {

        if (tenantId == null || tenantId.isBlank()) {
            tenantId = "public";
        }
        System.out.println("tenantId:  "+tenantId);

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUserName(),
                        request.getPassword()));

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        return Map.of("access_token", jwtUtil.generateToken(userDetails, tenantId));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(@Valid @RequestBody LogOutRequest request) {
        String token = request.getToken();

        // Check if already logged out
        if (blacklistService.isTokenBlacklisted(token)) {
            return ResponseEntity.ok(new LogoutResponse("Already logged out", true, LocalDateTime.now()));
        }

        // Validate token (allow expired)
        try {
            if (!jwtUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(new LogoutResponse("Invalid token", false, LocalDateTime.now()));
            }
        } catch (ExpiredJwtException e) {
            log.info("Attempting to blacklist expired token");
        }

        // Blacklist token and clear context
        blacklistService.blacklistToken(token);
        SecurityContextHolder.clearContext();

        log.info("User logged out successfully");

        return ResponseEntity.ok(new LogoutResponse(
                "Successfully logged out.",
                true,
                LocalDateTime.now()));
    }

}
