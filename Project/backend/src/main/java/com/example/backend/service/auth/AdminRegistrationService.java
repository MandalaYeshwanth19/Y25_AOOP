
package com.example.backend.service.auth;

import com.example.backend.dto.auth.AdminRegistrationRequest;
import com.example.backend.dto.auth.AdminRegistrationResponse;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.organization.OrganizationRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AdminRegistrationService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    public AdminRegistrationService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository) {

        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public AdminRegistrationResponse registerAdmin(AdminRegistrationRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        Organization organization = new Organization();

        organization.configureOrganization(
                request.getOrganizationName(),
                generateOrganizationCode(),
                request.getOrganizationType()
        );

        Organization savedOrganization = organizationRepository.save(organization);

        User user = new User();

        user.configureAccount(
                request.getFullName(),
                request.getEmail(),
                request.getPassword(),
                UserRole.ADMIN,
                savedOrganization,
                true
        );

        userRepository.save(user);

        return new AdminRegistrationResponse(
                "Registration successful",
                savedOrganization.getOrganizationCode()
        );
    }

    private String generateOrganizationCode() {

        String organizationCode;

        do {
            organizationCode = "FB-" +
                    UUID.randomUUID()
                            .toString()
                            .substring(0, 6)
                            .toUpperCase();

        } while (organizationRepository.existsByOrganizationCodeIgnoreCase(organizationCode));

        return organizationCode;
    }
}