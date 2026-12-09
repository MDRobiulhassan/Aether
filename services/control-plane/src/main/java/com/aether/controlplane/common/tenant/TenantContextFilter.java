package com.aether.controlplane.common.tenant;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

public class TenantContextFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-Id";

    private final TenantAccessPort membership;

    public TenantContextFilter(TenantAccessPort membership) {
        this.membership = membership;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof TenantPrincipal principal) {
                UUID userId = principal.getUserId();
                TenantContext.set(null, userId);

                String header = request.getHeader(TENANT_HEADER);
                if (header != null && !header.isBlank()) {
                    UUID tenantId;
                    try {
                        tenantId = UUID.fromString(header.trim());
                    } catch (IllegalArgumentException e) {
                        response.sendError(HttpStatus.BAD_REQUEST.value(), "Invalid organization id");
                        return;
                    }
                    if (!membership.hasAccess(tenantId, userId)) {
                        response.sendError(HttpStatus.FORBIDDEN.value(), "Not a member of this organization");
                        return;
                    }
                    TenantContext.set(tenantId, userId);
                }
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
