
package com.example.backend.repository.user;

import com.example.backend.entity.user.User;
import com.example.backend.entity.organization.Organization;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);

    List<User> findByOrganization(Organization organization);

    long countByOrganization(Organization organization);

    long countByOrganizationAndActiveTrue(Organization organization);
}
