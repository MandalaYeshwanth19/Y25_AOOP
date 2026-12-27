
package com.example.backend.repository.analytics;

import com.example.backend.entity.analytics.FeedbackAnalysis;
import com.example.backend.entity.organization.Organization;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FeedbackAnalysisRepository
        extends JpaRepository<FeedbackAnalysis, Long> {

    List<FeedbackAnalysis>
    findByOrganizationAndDateRangeOrderByGeneratedAtDesc(
            Organization organization,
            String dateRange
    );

    List<FeedbackAnalysis>
    findByOrganizationAndCategoryIdAndDateRangeOrderByGeneratedAtDesc(
            Organization organization,
            Long categoryId,
            String dateRange
    );

    Optional<FeedbackAnalysis>
    findFirstByOrganizationAndCategoryIsNullAndDateRangeOrderByGeneratedAtDesc(
            Organization organization,
            String dateRange
    );

    Optional<FeedbackAnalysis>
    findFirstByOrganizationAndCategoryIdAndDateRangeOrderByGeneratedAtDesc(
            Organization organization,
            Long categoryId,
            String dateRange
    );
}
