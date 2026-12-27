
package com.example.backend.service.respondent;

import com.example.backend.dto.respondent.AvailableFeedbackFormResponse;
import com.example.backend.dto.dashboard.RecentSubmissionResponse;
import com.example.backend.dto.respondent.RespondentDashboardResponse;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.feedback.submission.FeedbackSubmission;
import com.example.backend.entity.user.User;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.form.FeedbackFormRepository;
import com.example.backend.repository.feedback.submission.FeedbackSubmissionRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RespondentDashboardService {

    private final UserRepository userRepository;
    private final FeedbackFormRepository feedbackFormRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;

    public RespondentDashboardService(
            UserRepository userRepository,
            FeedbackFormRepository feedbackFormRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository
    ) {
        this.userRepository = userRepository;
        this.feedbackFormRepository = feedbackFormRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
    }

    @Transactional(readOnly = true)
    public RespondentDashboardResponse getDashboard(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (!user.isActive()
                || user.getOrganization() == null
                || !user.getOrganization().isActive()) {
            throw new IllegalArgumentException("User account is inactive");
        }

        if (user.getRole() != UserRole.RESPONDENT) {
            throw new IllegalArgumentException(
                    "Only respondents can access this dashboard"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        List<FeedbackForm> forms =
                feedbackFormRepository.findByOrganizationAndPublishedTrue(
                        user.getOrganization()
                );

        List<AvailableFeedbackFormResponse> availableForms = forms.stream()
                .filter(form ->
                        (form.getStartDate() == null
                                || !now.isBefore(form.getStartDate()))
                                && (form.getEndDate() == null
                                || !now.isAfter(form.getEndDate()))
                )
                .filter(form ->
                        Boolean.TRUE.equals(form.getAllowMultipleSubmissions())
                                || !feedbackSubmissionRepository
                                .existsByRespondentIdAndFeedbackFormId(
                                        userId,
                                        form.getId()
                                )
                )
                .map(form -> new AvailableFeedbackFormResponse(
                        form.getId(),
                        form.getCategory().getName(),
                        form.getEstimatedTime(),
                        form.getTitle(),
                        form.getOrganization().getName(),
                        form.getDescription()
                ))
                .toList();

        List<RecentSubmissionResponse> recentSubmissions =
                feedbackSubmissionRepository
                        .findByRespondentOrderBySubmittedAtDesc(user)
                        .stream()
                        .map(submission -> new RecentSubmissionResponse(
                                submission.getId(),
                                submission.getFeedbackForm().getTitle(),
                                submission.getFeedbackForm().getOrganization().getName(),
                                submission.getFeedbackForm().getCategory().getName(),
                                submission.getSubmittedAt()
                        ))
                        .toList();

        String initials = buildInitials(user.getFullName());

        return new RespondentDashboardResponse(
                user.getFullName(),
                initials,
                availableForms,
                recentSubmissions
        );
    }

    private String buildInitials(String fullName) {
        if (fullName == null) {
            return "";
        }

        String trimmed = fullName.trim();
        if (trimmed.isEmpty()) {
            return "";
        }

        String[] nameParts = trimmed.split("\\s+");

        return nameParts.length > 1
                ? (
                nameParts[0].substring(0, 1)
                        + nameParts[nameParts.length - 1].substring(0, 1)
        ).toUpperCase()
                : nameParts[0].substring(0, 1).toUpperCase();
    }
}
