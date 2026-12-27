
package com.example.backend.service.settings;

import com.example.backend.dto.settings.AdminProfileResponse;
import com.example.backend.dto.settings.AdminProfileUpdateRequest;
import com.example.backend.dto.settings.ChangePasswordRequest;
import com.example.backend.dto.settings.NotificationPreferencesRequest;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminSettingsService {

    private final UserRepository userRepository;

    public AdminSettingsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public AdminProfileResponse getSettings(Long userId) {
        User user = getAdmin(userId);
        return mapToResponse(user);
    }

    @Transactional
    public AdminProfileResponse updateProfile(
            Long userId,
            AdminProfileUpdateRequest request
    ) {
        User user = getAdmin(userId);

        String email = request.getEmail().trim();

        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(user.getId())) {
                throw new IllegalArgumentException("Email is already in use");
            }
        });

        user.updateProfile(request.getName().trim(), email);

        return mapToResponse(userRepository.save(user));
    }

    @Transactional
    public AdminProfileResponse updatePreferences(
            Long userId,
            NotificationPreferencesRequest request
    ) {
        User user = getAdmin(userId);

        if (request.getEmailNotifications() == null
                || request.getFeedbackReminders() == null) {
            throw new IllegalArgumentException(
                    "Both notification preferences are required"
            );
        }

        user.updateNotificationPreferences(
                request.getEmailNotifications(),
                request.getFeedbackReminders()
        );

        return mapToResponse(userRepository.save(user));
    }

    @Transactional
    public void changePassword(
            Long userId,
            ChangePasswordRequest request
    ) {
        User user = getAdmin(userId);

        if (!user.getPassword().equals(request.getCurrentPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password"
            );
        }

        user.changePassword(request.getNewPassword());
        userRepository.save(user);
    }

    private User getAdmin(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException(
                    "Only administrators can access these settings"
            );
        }

        if (!user.isActive()) {
            throw new IllegalStateException("User account is inactive");
        }

        return user;
    }

    private AdminProfileResponse mapToResponse(User user) {
        return new AdminProfileResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole().name(),
                user.getOrganization().getName(),
                Boolean.TRUE.equals(user.getEmailNotifications()),
                Boolean.TRUE.equals(user.getFeedbackReminders())
        );
    }
}
