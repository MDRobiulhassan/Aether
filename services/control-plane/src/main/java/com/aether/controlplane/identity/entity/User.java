package com.aether.controlplane.identity.entity;

import com.aether.controlplane.common.entity.SoftDeletableEntity;
import com.aether.controlplane.identity.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

@Entity
@Getter
@Setter
@NoArgsConstructor
@SQLRestriction("deleted_at IS NULL")
@Table(name = "users")
public class User extends SoftDeletableEntity {

    public static final int NAME_MAX_LENGTH = 120;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    private String passwordHash;

    @Column(length = 2048)
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    private Instant emailVerifiedAt;

    private Instant tokensValidAfter;

    public static String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    public void setEmail(String email) {
        this.email = normalizeEmail(email);
    }

    public boolean isEmailVerified() {
        return emailVerifiedAt != null;
    }

    public boolean isTokenRevoked(Instant issuedAt) {
        return tokensValidAfter != null
            && issuedAt.isBefore(tokensValidAfter.truncatedTo(ChronoUnit.SECONDS));
    }
}
