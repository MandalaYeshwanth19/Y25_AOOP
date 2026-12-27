
package com.example.backend.repository.feedback.category;

import com.example.backend.entity.feedback.category.FeedbackCategory;
import com.example.backend.entity.organization.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackCategoryRepository
        extends JpaRepository<FeedbackCategory, Long> {

    List<FeedbackCategory> findByOrganization(
            Organization organization
    );

    List<FeedbackCategory> findByOrganizationAndActiveTrue(
            Organization organization
    );

    Optional<FeedbackCategory> findByIdAndOrganization(
            Long id,
            Organization organization
    );

    Optional<FeedbackCategory> findByIdAndOrganizationAndActiveTrue(
            Long id,
            Organization organization
    );

    boolean existsByNameIgnoreCaseAndOrganization(
            String name,
            Organization organization
    );

    long countByOrganizationAndActiveTrue(
            Organization organization
    );
}
