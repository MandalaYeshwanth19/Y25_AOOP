
package com.example.backend.repository.feedback.form;

import com.example.backend.entity.feedback.category.FeedbackCategory;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.organization.Organization;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FeedbackFormRepository
        extends JpaRepository<FeedbackForm, Long> {

    List<FeedbackForm> findByOrganization(Organization organization);

    List<FeedbackForm> findByOrganizationAndPublishedTrue(
            Organization organization
    );

    List<FeedbackForm> findByOrganizationAndCategoryAndPublishedTrue(
            Organization organization,
            FeedbackCategory category
    );

    Optional<FeedbackForm> findByIdAndOrganization(
            Long id,
            Organization organization
    );

    List<FeedbackForm> findByOrganizationAndPublishedTrueAndAllowMultipleSubmissionsTrue(
            Organization organization
    );

    long countByOrganizationAndPublishedTrue(Organization organization);

    long countByOrganization(Organization organization);

    @Query("""
            SELECT COUNT(form.id)
            FROM FeedbackForm form
            WHERE form.organization.id = :organizationId
            AND form.published = true
            AND (form.startDate IS NULL OR form.startDate <= :currentDateTime)
            AND (form.endDate IS NULL OR form.endDate >= :currentDateTime)
            """)
    long countActiveForms(
            @Param("organizationId") Long organizationId,
            @Param("currentDateTime") LocalDateTime currentDateTime
    );
}
