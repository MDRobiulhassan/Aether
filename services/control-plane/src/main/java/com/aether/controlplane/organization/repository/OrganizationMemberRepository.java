package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.OrganizationMember;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, UUID> {

    @Query("""
        select count(membership) > 0 from OrganizationMember membership
        join membership.organization organization
        where organization.id = :organizationId and membership.user.id = :userId
          and organization.deletedAt is null
        """)
    boolean existsByOrganizationIdAndUserId(@Param("organizationId") UUID organizationId,
                                            @Param("userId") UUID userId);

    @Query("""
        select count(rolePermission) > 0
        from OrganizationMember membership, RolePermission rolePermission
        where rolePermission.role = membership.role
          and membership.organization.id = :organizationId
          and membership.user.id = :userId
          and rolePermission.permission.code = :permissionCode
        """)
    boolean hasPermission(@Param("organizationId") UUID organizationId,
                          @Param("userId") UUID userId,
                          @Param("permissionCode") String permissionCode);

    boolean existsByOrganizationIdAndUserEmail(UUID organizationId, String email);

    @Query("""
        select membership from OrganizationMember membership
        join fetch membership.organization organization
        join fetch membership.role
        where membership.user.id = :userId and organization.deletedAt is null
        order by organization.name
        """)
    List<OrganizationMember> findAllOfUser(@Param("userId") UUID userId);

    @Query("""
        select membership from OrganizationMember membership
        join fetch membership.user
        join fetch membership.role
        where membership.organization.id = :organizationId
        order by membership.createdAt
        """)
    List<OrganizationMember> findAllOfOrganization(@Param("organizationId") UUID organizationId);

    Optional<OrganizationMember> findByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    Optional<OrganizationMember> findByIdAndOrganizationId(UUID id, UUID organizationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select membership from OrganizationMember membership
        where membership.organization.id = :organizationId and membership.role.id = :roleId
        """)
    List<OrganizationMember> lockByRole(@Param("organizationId") UUID organizationId,
                                        @Param("roleId") UUID roleId);
}
