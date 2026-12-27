
package com.example.backend.repository.notification;

import com.example.backend.entity.notification.Notification;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientAndOrganizationOrderByCreatedAtDesc(
            User recipient,
            Organization organization
    );

    Optional<Notification> findByIdAndRecipientAndOrganization(
            Long id,
            User recipient,
            Organization organization
    );

    List<Notification> findByRecipientAndOrganizationAndIsReadFalse(
            User recipient,
            Organization organization
    );

    long countByRecipientAndOrganizationAndIsReadFalse(
            User recipient,
            Organization organization
    );
}
