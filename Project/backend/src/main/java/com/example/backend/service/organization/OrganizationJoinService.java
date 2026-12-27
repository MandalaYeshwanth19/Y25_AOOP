
package com.example.backend.service.organization;

import com.example.backend.dto.organization.JoinOrganizationRequest;
import com.example.backend.dto.organization.JoinOrganizationResponse;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.organization.OrganizationRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationJoinService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    public OrganizationJoinService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository) {

        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public JoinOrganizationResponse joinOrganization(
            JoinOrganizationRequest request) {

        // 1. Validate password confirmation
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        // 2. Validate account type
        UserRole accountType = request.getAccountType();

        if (accountType == UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Administrator registration is not allowed here"
            );
        }

        if (accountType != UserRole.RESPONDENT
                && accountType != UserRole.MEMBER) {
            throw new IllegalArgumentException("Invalid account type");
        }

        // 3. Find organization using organization code (case-insensitive, trimmed)
        if (request.getOrganizationCode() == null || request.getOrganizationCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Organization code is required");
        }

        String organizationCode = request.getOrganizationCode().trim();

        Organization organization = organizationRepository
                .findByOrganizationCodeIgnoreCase(organizationCode)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid organization code"
                ));

        // 4. Check whether organization is active
        if (!organization.isActive()) {
            throw new IllegalArgumentException(
                    "This organization is currently inactive"
            );
        }

        // 5. Check if user already exists
        String email = request.getEmail().trim().toLowerCase();
        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null) {
            // Verify user belongs to this organization
            if (!user.getOrganization().getId().equals(organization.getId())) {
                throw new IllegalArgumentException(
                        "Email is already registered with another organization"
                );
            }

            // Update password and activate user
            if (request.getFullName() != null && !request.getFullName().isBlank()) {
                user.updateFullName(request.getFullName().trim());
            }
            user.changePassword(request.getPassword());
            user.activate();

            User savedUser = userRepository.save(user);

            return new JoinOrganizationResponse(
                    "Account activated successfully. You can now log in.",
                    savedUser.getFullName(),
                    savedUser.getEmail(),
                    organization.getName(),
                    savedUser.getRole().name()
            );
        }

        // 6. Create new user
        user = new User();
        user.configureAccount(
                request.getFullName().trim(),
                email,
                request.getPassword(),
                accountType,
                organization,
                true
        );

        // 7. Save user
        User savedUser = userRepository.save(user);

        // 8. Return registration response
        return new JoinOrganizationResponse(
                "Successfully joined the organization",
                savedUser.getFullName(),
                savedUser.getEmail(),
                organization.getName(),
                savedUser.getRole().name()
        );
    }
}
