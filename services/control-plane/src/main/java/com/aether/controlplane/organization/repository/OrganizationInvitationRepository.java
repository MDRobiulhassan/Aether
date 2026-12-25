package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.OrganizationInvitation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationInvitationRepository extends JpaRepository<OrganizationInvitation, UUID> {

    @Query(value = "select auth_find_invitation_org(:hash)", nativeQuery = true)
    Optional<UUID> findOrganizationIdByTokenHash(@Param("hash") String hash);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from OrganizationInvitation i where i.tokenHash = :hash")
    Optional<OrganizationInvitation> findByTokenHashForUpdate(@Param("hash") String hash);

    @Query("""
        select i from OrganizationInvitation i join fetch i.role
        where i.organization.id = :organizationId and i.acceptedAt is null
        order by i.createdAt desc
        """)
    List<OrganizationInvitation> findPending(@Param("organizationId") UUID organizationId);

    Optional<OrganizationInvitation> findByIdAndOrganizationIdAndAcceptedAtIsNull(UUID id, UUID organizationId);

    @Modifying
    @Query("""
        delete from OrganizationInvitation i
        where i.organization.id = :organizationId and i.email = :email and i.acceptedAt is null
        """)
    void deletePending(@Param("organizationId") UUID organizationId, @Param("email") String email);
}
