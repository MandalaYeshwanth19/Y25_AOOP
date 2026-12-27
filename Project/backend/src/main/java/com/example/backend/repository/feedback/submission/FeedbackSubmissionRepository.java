
package com.example.backend.repository.feedback.submission;

import com.example.backend.entity.feedback.submission.FeedbackSubmission;
import com.example.backend.entity.user.User;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FeedbackSubmissionRepository
        extends JpaRepository<FeedbackSubmission, Long> {

    List<FeedbackSubmission> findByRespondentOrderBySubmittedAtDesc(
            User respondent
    );

    boolean existsByRespondentIdAndFeedbackFormId(
            Long respondentId,
            Long feedbackFormId
    );

    long countByRespondent(User respondent);

    long countByFeedbackFormId(Long feedbackFormId);

    @Query("""
            SELECT submission.feedbackForm.id, COUNT(submission.id)
            FROM FeedbackSubmission submission
            WHERE submission.feedbackForm.id IN :formIds
            GROUP BY submission.feedbackForm.id
            """)
    List<Object[]> countSubmissionsByFormIds(
            @Param("formIds") List<Long> formIds
    );

    @Query("""
            SELECT COUNT(submission.id)
            FROM FeedbackSubmission submission
            WHERE submission.feedbackForm.organization.id = :organizationId
            """)
    long countByOrganizationId(
            @Param("organizationId") Long organizationId
    );

    @Query("""
            SELECT submission
            FROM FeedbackSubmission submission
            WHERE submission.feedbackForm.organization.id = :organizationId
            ORDER BY submission.submittedAt DESC
            """)
    List<FeedbackSubmission> findRecentSubmissionsByOrganization(
            @Param("organizationId") Long organizationId,
            Pageable pageable
    );

    @Query("""
            SELECT FUNCTION('DATE', submission.submittedAt), COUNT(submission.id)
            FROM FeedbackSubmission submission
            WHERE submission.feedbackForm.organization.id = :organizationId
            AND submission.submittedAt >= :startDate
            AND submission.submittedAt < :endDate
            GROUP BY FUNCTION('DATE', submission.submittedAt)
            ORDER BY FUNCTION('DATE', submission.submittedAt)
            """)
    List<Object[]> findDailySubmissionCounts(
            @Param("organizationId") Long organizationId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("""
            SELECT submission
            FROM FeedbackSubmission submission
            WHERE submission.id = :submissionId
            AND submission.feedbackForm.organization.id = :organizationId
            """)
    Optional<FeedbackSubmission> findByIdAndOrganizationId(
            @Param("submissionId") Long submissionId,
            @Param("organizationId") Long organizationId
    );

    @Query("""
            SELECT submission
            FROM FeedbackSubmission submission
            WHERE submission.feedbackForm.organization.id = :organizationId
            AND (:formId IS NULL OR submission.feedbackForm.id = :formId)
            AND (:categoryId IS NULL OR submission.feedbackForm.category.id = :categoryId)
            AND (:startDate IS NULL OR submission.submittedAt >= :startDate)
            AND (:endDate IS NULL OR submission.submittedAt < :endDate)
            ORDER BY submission.submittedAt DESC
            """)
    List<FeedbackSubmission> findFilteredSubmissions(
            @Param("organizationId") Long organizationId,
            @Param("formId") Long formId,
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    @Query("""
            SELECT MAX(submission.submittedAt)
            FROM FeedbackSubmission submission
            WHERE submission.feedbackForm.organization.id = :organizationId
            AND (:categoryId IS NULL OR submission.feedbackForm.category.id = :categoryId)
            AND (:startDate IS NULL OR submission.submittedAt >= :startDate)
            AND (:endDate IS NULL OR submission.submittedAt < :endDate)
            """)
    Optional<LocalDateTime> findLatestSubmissionTime(
            @Param("organizationId") Long organizationId,
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}

