package com.aether.controlplane.common.tenant;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.common.security.AuthenticatedApiKey;
import com.aether.controlplane.common.security.AuthenticatedUser;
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

    private final TenantAccessPort tenantAccessPort;
    private final HandlerExceptionResolver exceptionResolver;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            try {
                establishTenantContext(request.getHeader(TENANT_HEADER));
            } catch (ApiException exception) {
                exceptionResolver.resolveException(request, response, null, exception);
                return;
            }
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private void establishTenantContext(String tenantHeader) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return;
        }
        if (authentication.getPrincipal() instanceof AuthenticatedApiKey apiKey) {
            TenantContext.set(apiKey.organizationId(), null);
        } else if (authentication.getPrincipal() instanceof AuthenticatedUser user) {
            establishUserTenantContext(tenantHeader, user.id());
        }
    }

    private void establishUserTenantContext(String tenantHeader, UUID userId) {
        TenantContext.set(null, userId);
        if (tenantHeader == null || tenantHeader.isBlank()) {
            return;
        }
        UUID tenantId = parseTenantId(tenantHeader.trim());
        if (!tenantAccessPort.hasAccess(tenantId, userId)) {
            throw new ApiException(ErrorCode.ACCESS_DENIED, "Not a member of this organization.");
        }
        TenantContext.set(tenantId, userId);
    }

    private UUID parseTenantId(String value) {
        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(ErrorCode.MALFORMED_REQUEST, "Invalid organization id.");
        }
    }
}
