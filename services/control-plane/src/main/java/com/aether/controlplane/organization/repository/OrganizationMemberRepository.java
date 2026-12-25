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
        select count(m) > 0 from OrganizationMember m join m.organization o
        where o.id = :organizationId and m.user.id = :userId and o.deletedAt is null
        """)
    boolean existsByOrganizationIdAndUserId(@Param("organizationId") UUID organizationId,
                                            @Param("userId") UUID userId);

    @Query("""
        select count(rp) > 0 from OrganizationMember m, RolePermission rp
        where rp.role = m.role and m.organization.id = :organizationId
          and m.user.id = :userId and rp.permission.code = :code
        """)
    boolean hasPermission(@Param("organizationId") UUID organizationId,
                          @Param("userId") UUID userId,
                          @Param("code") String code);

    boolean existsByOrganizationIdAndUserEmail(UUID organizationId, String email);

    @Query("""
        select m from OrganizationMember m join fetch m.organization o join fetch m.role
        where m.user.id = :userId and o.deletedAt is null
        order by o.name
        """)
    List<OrganizationMember> findAllOfUser(@Param("userId") UUID userId);

    @Query("""
        select m from OrganizationMember m join fetch m.user join fetch m.role
        where m.organization.id = :organizationId
        order by m.createdAt
        """)
    List<OrganizationMember> findAllOfOrganization(@Param("organizationId") UUID organizationId);

    Optional<OrganizationMember> findByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    Optional<OrganizationMember> findByIdAndOrganizationId(UUID id, UUID organizationId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select m from OrganizationMember m
        where m.organization.id = :organizationId and m.role.id = :roleId
        """)
    List<OrganizationMember> lockByRole(@Param("organizationId") UUID organizationId,
                                        @Param("roleId") UUID roleId);
}
