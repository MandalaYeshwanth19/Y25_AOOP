
package com.example.backend.service.organization;

import com.example.backend.dto.organization.AdminOrganizationRequest;
import com.example.backend.dto.organization.AdminOrganizationResponse;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.OrganizationType;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.form.FeedbackFormRepository;
import com.example.backend.repository.organization.OrganizationRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AdminOrganizationService {

    private final UserRepository userRepository;
    private final FeedbackFormRepository feedbackFormRepository;
    private final OrganizationRepository organizationRepository;

    public AdminOrganizationService(
            UserRepository userRepository,
            FeedbackFormRepository feedbackFormRepository,
            OrganizationRepository organizationRepository
    ) {
        this.userRepository = userRepository;
        this.feedbackFormRepository = feedbackFormRepository;
        this.organizationRepository = organizationRepository;
    }

    private User getAdmin(Long userId) {
        User admin = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Administrator not found"));

        if (admin.getRole() != UserRole.ADMIN || !admin.isActive()) {
            throw new RuntimeException("Access denied");
        }

        if (admin.getOrganization() == null
                || !admin.getOrganization().isActive()) {
            throw new RuntimeException("Organization is inactive");
        }

        return admin;
    }

    private AdminOrganizationResponse mapToResponse(
            Organization organization
    ) {
        // Ensure organization has a valid organizationCode
        if (organization.getOrganizationCode() == null || organization.getOrganizationCode().isBlank()) {
            organization.updateOrganizationCode(generateUniqueCode(organization.getName()));
            organization = organizationRepository.save(organization);
        }

        long userCount =
                userRepository.countByOrganization(organization);

        long activeFormCount =
                feedbackFormRepository.countActiveForms(
                        organization.getId(),
                        LocalDateTime.now()
                );

        return new AdminOrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getOrganizationType()
                        .name()
                        .toLowerCase()
                        .replace('_', '-'),
                organization.getEmail(),
                organization.getDescription(),
                organization.getPhone(),
                organization.getWebsite(),
                organization.isActive() ? "ACTIVE" : "INACTIVE",
                organization.getOrganizationCode(),
                userCount,
                activeFormCount,
                organization.getCreatedAt()
        );
    }

    private String generateUniqueCode(String orgName) {
        String prefix = "FB";
        if (orgName != null && !orgName.isBlank()) {
            String clean = orgName.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
            if (!clean.isEmpty()) {
                prefix = clean.substring(0, Math.min(clean.length(), 4));
            }
        }
        String code;
        do {
            code = prefix + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        } while (organizationRepository.existsByOrganizationCodeIgnoreCase(code));
        return code;
    }

    @Transactional
    public AdminOrganizationResponse getOrganization(Long userId) {
        User admin = getAdmin(userId);

        return mapToResponse(admin.getOrganization());
    }

    @Transactional
    public AdminOrganizationResponse updateOrganization(
            Long userId,
            AdminOrganizationRequest request
    ) {
        User admin = getAdmin(userId);

        Organization organization = admin.getOrganization();

        organization.updateDetails(
                request.getName().trim(),
                request.getType(),
                request.getEmail().trim().toLowerCase(),
                request.getDescription(),
                request.getPhone(),
                request.getWebsite()
        );

        return mapToResponse(organization);
    }
}
