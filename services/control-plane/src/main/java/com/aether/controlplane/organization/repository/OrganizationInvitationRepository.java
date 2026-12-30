package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.OrganizationInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationInvitationRepository extends JpaRepository<OrganizationInvitation, UUID> {

    @Query(value = "select auth_find_invitation_org(:tokenHash)", nativeQuery = true)
    Optional<UUID> findOrganizationIdByTokenHash(@Param("tokenHash") String tokenHash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select invitation from OrganizationInvitation invitation where invitation.tokenHash = :tokenHash")
    Optional<OrganizationInvitation> findByTokenHashForUpdate(@Param("tokenHash") String tokenHash);

    @Query("""
        select invitation from OrganizationInvitation invitation join fetch invitation.role
        where invitation.organization.id = :organizationId
          and invitation.acceptedAt is null
          and invitation.expiresAt > :currentTime
        order by invitation.createdAt desc
        """)
    List<OrganizationInvitation> findPending(@Param("organizationId") UUID organizationId,
                                             @Param("currentTime") Instant currentTime);

    Optional<OrganizationInvitation> findByIdAndOrganizationIdAndAcceptedAtIsNull(UUID id, UUID organizationId);

    @Modifying
    @Query("""
        delete from OrganizationInvitation invitation
        where invitation.organization.id = :organizationId and invitation.email = :email
          and invitation.acceptedAt is null
        """)
    void deletePending(@Param("organizationId") UUID organizationId, @Param("email") String email);

    Optional<OrganizationInvitation> findByOrganizationIdAndEmailAndAcceptedAtIsNull(UUID organizationId, String email);
}
