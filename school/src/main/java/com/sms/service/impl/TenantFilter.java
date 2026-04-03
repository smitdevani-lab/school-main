package com.sms.service.impl;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sms.util.JwtUtil;
import com.sms.util.TenantContext;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TenantFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        if (request.getRequestURI().contains("/auth/login")) {
            String tenant = request.getHeader("X-Tenant-ID");
            if (tenant == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");

                String json = """
                        {
                            "status": 400,
                            "error": "Bad Request",
                            "message": "Tenant header missing",
                            "path": "%s"
                        }
                        """.formatted(request.getRequestURI());

                response.getWriter().write(json);
                return;
            }
            TenantContext.setTenant(tenant);
            filterChain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("Authorization").substring(7);
        String tenant = jwtUtil.extractTenant(token);
        TenantContext.setTenant(tenant != null ? tenant : "public");

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}