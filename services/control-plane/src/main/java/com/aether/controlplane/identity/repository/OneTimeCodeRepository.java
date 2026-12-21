package com.aether.controlplane.identity.repository;

import com.aether.controlplane.identity.entity.OneTimeCode;
import com.aether.controlplane.identity.enums.OtpPurpose;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface OneTimeCodeRepository extends JpaRepository<OneTimeCode, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select c from OneTimeCode c
        where c.user.id = :userId and c.purpose = :purpose
          and c.usedAt is null and c.expiresAt > :now
        order by c.createdAt desc
        """)
    List<OneTimeCode> findActiveForUpdate(@Param("userId") UUID userId, @Param("purpose") OtpPurpose purpose, @Param("now") Instant now);

    boolean existsByUserIdAndPurposeAndCreatedAtAfter(UUID userId, OtpPurpose purpose, Instant threshold);

    @Modifying
    @Query("""
        update OneTimeCode c set c.usedAt = :now
        where c.user.id = :userId and c.purpose = :purpose and c.usedAt is null
        """)
    int invalidateActive(@Param("userId") UUID userId, @Param("purpose") OtpPurpose purpose, @Param("now") Instant now);
}
