
package com.example.backend.service.notification;

import com.example.backend.dto.notification.NotificationResponse;
import com.example.backend.entity.notification.Notification;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.notification.NotificationRepository;
import com.example.backend.repository.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminNotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public AdminNotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository
    ) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public List<NotificationResponse> getNotifications(Long userId) {
        User admin = getAdmin(userId);
        Organization organization = admin.getOrganization();

        return notificationRepository
                .findByRecipientAndOrganizationOrderByCreatedAtDesc(
                        admin,
                        organization
                )
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Transactional
    public NotificationResponse markAsRead(Long userId, Long notificationId) {
        User admin = getAdmin(userId);

        Notification notification = notificationRepository
                .findByIdAndRecipientAndOrganization(
                        notificationId,
                        admin,
                        admin.getOrganization()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Notification not found.")
                );

        notification.markAsRead();

        return convertToResponse(notificationRepository.save(notification));
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        User admin = getAdmin(userId);

        List<Notification> notifications = notificationRepository
                .findByRecipientAndOrganizationAndIsReadFalse(
                        admin,
                        admin.getOrganization()
                );

        notifications.forEach(Notification::markAsRead);

        notificationRepository.saveAll(notifications);
    }

    private User getAdmin(Long userId) {
        User admin = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found.")
                );

        if (!admin.isActive()) {
            throw new IllegalArgumentException("User account is inactive.");
        }

        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Only administrators can access notifications."
            );
        }

        if (admin.getOrganization() == null ||
                !admin.getOrganization().isActive()) {
            throw new IllegalArgumentException(
                    "Administrator organization is unavailable."
            );
        }

        return admin;
    }

    private NotificationResponse convertToResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getIsRead(),
                notification.getCreatedAt()
        );
    }
}
