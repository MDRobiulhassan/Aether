package com.aether.controlplane.common.security;

import com.aether.controlplane.common.tenant.TenantPrincipal;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.UUID;

@Getter
public class CustomUserDetails implements UserDetails, TenantPrincipal {

    private final UUID id;
    private final String email;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;
    private final boolean enabled;
    private final Instant tokensValidAfter;

    public CustomUserDetails(
        UUID id,
        String email,
        String password,
        Collection<? extends GrantedAuthority> authorities,
        boolean enabled, Instant tokensValidAfter
    ) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
        this.enabled = enabled;
        this.tokensValidAfter = tokensValidAfter;
    }

    @Override
    public UUID getUserId() {
        return id;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    public boolean isTokenRevoked(Instant issuedAt) {
        return tokensValidAfter != null
            && issuedAt.isBefore(tokensValidAfter.truncatedTo(ChronoUnit.SECONDS));
    }
}
