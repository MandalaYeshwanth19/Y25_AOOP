
package com.example.backend.service.auth;

import com.example.backend.dto.auth.LoginRequest;
import com.example.backend.dto.auth.LoginResponse;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.repository.organization.OrganizationRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;

    public LoginService(UserRepository userRepository, OrganizationRepository organizationRepository) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid email or password"
                ));

        if (!user.getPassword().equals(request.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password"
            );
        }

        if (!user.isActive()) {
            throw new IllegalArgumentException(
                    "Your account is inactive"
            );
        }

        Organization organization = user.getOrganization();

        if (!organization.isActive()) {
            throw new IllegalArgumentException(
                    "Your organization is inactive"
            );
        }

        if (organization.getOrganizationCode() == null || organization.getOrganizationCode().isBlank()) {
            String prefix = "FB";
            if (organization.getName() != null && !organization.getName().isBlank()) {
                String clean = organization.getName().replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
                if (!clean.isEmpty()) {
                    prefix = clean.substring(0, Math.min(clean.length(), 4));
                }
            }
            String code;
            do {
                code = prefix + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            } while (organizationRepository.existsByOrganizationCodeIgnoreCase(code));

            organization.updateOrganizationCode(code);
            organization = organizationRepository.save(organization);
        }

        return new LoginResponse(
                "Login successful",
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                organization.getId(),
                organization.getName(),
                organization.getOrganizationCode()
        );
    }
}
