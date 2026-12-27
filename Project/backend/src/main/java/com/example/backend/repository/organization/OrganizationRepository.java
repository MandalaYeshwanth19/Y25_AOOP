
package com.example.backend.repository.organization;

import com.example.backend.entity.organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    boolean existsByOrganizationCodeIgnoreCase(String organizationCode);

    boolean existsByOrganizationCode(String organizationCode);

    Optional<Organization> findByOrganizationCodeIgnoreCase(String organizationCode);

    Optional<Organization> findByOrganizationCode(String organizationCode);
}
