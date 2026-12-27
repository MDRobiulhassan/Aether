package com.aether.controlplane.identity.repository;

import com.aether.controlplane.identity.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select refreshToken from RefreshToken refreshToken where refreshToken.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("""
        update RefreshToken refreshToken set refreshToken.revokedAt = :now
        where refreshToken.familyId = :familyId and refreshToken.revokedAt is null
        """)
    int revokeFamily(@Param("familyId") UUID familyId, @Param("now") Instant now);

    @Modifying
    @Query("""
        update RefreshToken refreshToken set refreshToken.revokedAt = :now
        where refreshToken.user.id = :userId and refreshToken.revokedAt is null
        """)
    int revokeAllByUser(@Param("userId") UUID userId, @Param("now") Instant now);
}
