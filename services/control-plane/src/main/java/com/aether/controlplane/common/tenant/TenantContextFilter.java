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

    private static final String ORG_HEADER = "X-Organization-Id";

    private final OrganizationMembershipPort membership;

    public TenantContextFilter(OrganizationMembershipPort membership) {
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

                String header = request.getHeader(ORG_HEADER);
                if (header != null && !header.isBlank()) {
                    UUID orgId;
                    try {
                        orgId = UUID.fromString(header.trim());
                    } catch (IllegalArgumentException e) {
                        response.sendError(HttpStatus.BAD_REQUEST.value(), "Invalid organization id");
                        return;
                    }
                    if (!membership.isMember(orgId, userId)) {
                        response.sendError(HttpStatus.FORBIDDEN.value(), "Not a member of this organization");
                        return;
                    }
                    TenantContext.set(orgId, userId);
                }
            }
            chain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
