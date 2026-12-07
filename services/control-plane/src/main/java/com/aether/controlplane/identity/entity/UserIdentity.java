package com.aether.controlplane.identity.entity;

import com.aether.controlplane.common.entity.CreatedEntity;
import com.aether.controlplane.identity.enums.AuthProvider;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
    name = "user_identities",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_user_identity_provider_subject",
        columnNames = {"provider", "provider_subject"}
    )
)
public class UserIdentity extends CreatedEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AuthProvider provider;

    @Column(nullable = false)
    private String providerSubject;

    private String providerEmail;

    private Instant lastLoginAt;
}
