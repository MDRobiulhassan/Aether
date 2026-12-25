package com.aether.controlplane.common.tenant;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.UUID;

@RequiredArgsConstructor
public class TenantContextFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-Id";

    private final TenantAccessPort membership;
    private final HandlerExceptionResolver errorResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof TenantPrincipal principal) {
                try {
                    establish(request.getHeader(TENANT_HEADER), principal.getUserId());
                } catch (ApiException e) {
                    errorResolver.resolveException(request, response, null, e);
                    return;
                }
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void establish(String header, UUID userId) {
        TenantContext.set(null, userId);
        if (header == null || header.isBlank()) {
            return;
        }
        UUID tenantId = parse(header.trim());
        if (!membership.hasAccess(tenantId, userId)) {
            throw new ApiException(ErrorCode.ACCESS_DENIED, "Not a member of this organization.");
        }
        TenantContext.set(tenantId, userId);
    }

    private UUID parse(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException e) {
            throw new ApiException(ErrorCode.MALFORMED_REQUEST, "Invalid organization id.");
        }
    }
}
