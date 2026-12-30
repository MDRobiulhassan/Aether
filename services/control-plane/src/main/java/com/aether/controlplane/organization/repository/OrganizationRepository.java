package com.aether.controlplane.organization.repository;

import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.entity.OrganizationInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
}
