
package com.example.backend.service.user;

import com.example.backend.dto.user.AdminUserRequest;
import com.example.backend.dto.user.AdminUserResponse;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private User getAdmin(Long userId) {
        User admin = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Administrator not found"));

        if (admin.getRole() != UserRole.ADMIN || !admin.isActive()) {
            throw new RuntimeException("Access denied");
        }

        if (admin.getOrganization() == null || !admin.getOrganization().isActive()) {
            throw new RuntimeException("Organization is inactive");
        }

        return admin;
    }

    private void validateStatus(String status) {
        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            throw new RuntimeException("Invalid user status");
        }
    }

    private AdminUserResponse mapToResponse(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive() ? "ACTIVE" : "INACTIVE",
                user.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponse> getUsers(Long adminId) {
        User admin = getAdmin(adminId);
        Organization organization = admin.getOrganization();

        return userRepository.findByOrganization(organization)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public AdminUserResponse addUser(Long adminId, AdminUserRequest request) {
        User admin = getAdmin(adminId);

        validateStatus(request.getStatus());

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email address is already registered");
        }

        User newUser = new User();
        newUser.configureAccount(
                request.getName().trim(),
                email,
                UUID.randomUUID().toString(),
                request.getRole(),
                admin.getOrganization(),
                "ACTIVE".equals(request.getStatus())
        );

        return mapToResponse(userRepository.save(newUser));
    }

    @Transactional
    public AdminUserResponse updateUser(
            Long adminId,
            Long targetUserId,
            AdminUserRequest request
    ) {
        User admin = getAdmin(adminId);
        validateStatus(request.getStatus());

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!targetUser.getOrganization().getId()
                .equals(admin.getOrganization().getId())) {
            throw new RuntimeException("User does not belong to your organization");
        }

        if (admin.getId().equals(targetUserId)
                && (!request.getRole().equals(UserRole.ADMIN)
                || "INACTIVE".equals(request.getStatus()))) {
            throw new RuntimeException("You cannot remove your own administrator access");
        }

        String email = request.getEmail().trim().toLowerCase();

        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(targetUserId)) {
                throw new RuntimeException("Email address is already registered");
            }
        });

        targetUser.updateAccountDetails(
                request.getName().trim(),
                email,
                request.getRole(),
                "ACTIVE".equals(request.getStatus())
        );

        return mapToResponse(userRepository.save(targetUser));
    }

    @Transactional
    public void deleteUser(Long adminId, Long targetUserId) {
        User admin = getAdmin(adminId);

        if (admin.getId().equals(targetUserId)) {
            throw new RuntimeException("You cannot deactivate your own account");
        }

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!targetUser.getOrganization().getId()
                .equals(admin.getOrganization().getId())) {
            throw new RuntimeException("User does not belong to your organization");
        }

        targetUser.deactivate();
        userRepository.save(targetUser);
    }
}
