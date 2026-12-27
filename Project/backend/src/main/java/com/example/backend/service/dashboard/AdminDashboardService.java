
package com.example.backend.service.dashboard;

import com.example.backend.dto.dashboard.AdminDashboardResponse;
import com.example.backend.dto.dashboard.DashboardMetricsResponse;
import com.example.backend.dto.dashboard.FeedbackActivityResponse;
import com.example.backend.dto.dashboard.RecentFeedbackResponse;
import com.example.backend.dto.reports.SentimentDistributionResponse;
import com.example.backend.dto.analytics.SentimentMetricResponse;
import com.example.backend.entity.feedback.submission.FeedbackAnswer;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.feedback.submission.FeedbackSubmission;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.QuestionType;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.submission.FeedbackAnswerRepository;
import com.example.backend.repository.feedback.form.FeedbackFormRepository;
import com.example.backend.repository.feedback.submission.FeedbackSubmissionRepository;
import com.example.backend.repository.user.UserRepository;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AdminDashboardService {

    private final UserRepository userRepository;
    private final FeedbackFormRepository feedbackFormRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;

    public AdminDashboardService(
            UserRepository userRepository,
            FeedbackFormRepository feedbackFormRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository,
            FeedbackAnswerRepository feedbackAnswerRepository
    ) {
        this.userRepository = userRepository;
        this.feedbackFormRepository = feedbackFormRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
        this.feedbackAnswerRepository = feedbackAnswerRepository;
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse getDashboard(Long userId) {

        User admin = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Administrator not found"));

        if (!admin.isActive()) {
            throw new IllegalArgumentException("Administrator account is inactive");
        }

        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Access denied");
        }

        Organization organization = admin.getOrganization();

        if (organization == null || !organization.isActive()) {
            throw new IllegalArgumentException("Organization is inactive");
        }

        Long organizationId = organization.getId();

        LocalDateTime now = LocalDateTime.now();

        Long totalFeedback = feedbackSubmissionRepository
                .countByOrganizationId(organizationId);

        Long activeForms = feedbackFormRepository
                .countActiveForms(organizationId, now);

        Double averageRating = feedbackAnswerRepository
                .calculateAverageRating(organizationId);

        if (averageRating == null) {
            averageRating = 0.0;
        }

        Long totalUsers = userRepository
                .countByOrganization(organization);

        Long activeUsers = userRepository
                .countByOrganizationAndActiveTrue(organization);

        DashboardMetricsResponse metrics = new DashboardMetricsResponse(
                totalFeedback,
                activeForms,
                averageRating,
                totalUsers,
                activeUsers
        );

        List<FeedbackActivityResponse> activity =
                getFeedbackActivity(organizationId);

        List<RecentFeedbackResponse> recentSubmissions =
                getRecentSubmissions(organizationId);

        SentimentDistributionResponse sentiment =
                new SentimentDistributionResponse(
                        new SentimentMetricResponse(0L, null),
                        new SentimentMetricResponse(0L, null),
                        new SentimentMetricResponse(0L, null)
                );

        return new AdminDashboardResponse(
                metrics,
                activity,
                sentiment,
                recentSubmissions
        );
    }

    private List<FeedbackActivityResponse> getFeedbackActivity(
            Long organizationId
    ) {

        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(6);
        LocalDate endDate = today.plusDays(1);

        List<Object[]> dailyCounts =
                feedbackSubmissionRepository.findDailySubmissionCounts(
                        organizationId,
                        startDate.atStartOfDay(),
                        endDate.atStartOfDay()
                );

        Map<LocalDate, Long> countMap = new HashMap<>();

        for (Object[] result : dailyCounts) {
            LocalDate date = convertToLocalDate(result[0]);
            Long count = ((Number) result[1]).longValue();

            countMap.put(date, count);
        }

        List<FeedbackActivityResponse> activity = new ArrayList<>();

        for (int i = 0; i < 7; i++) {

            LocalDate date = startDate.plusDays(i);

            String day = date.getDayOfWeek()
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            Long count = countMap.getOrDefault(date, 0L);

            activity.add(new FeedbackActivityResponse(day, count));
        }

        return activity;
    }

    private List<RecentFeedbackResponse> getRecentSubmissions(
            Long organizationId
    ) {

        List<FeedbackSubmission> submissions =
                feedbackSubmissionRepository.findRecentSubmissionsByOrganization(
                        organizationId,
                        PageRequest.of(0, 5)
                );

        List<RecentFeedbackResponse> responses = new ArrayList<>();

        for (FeedbackSubmission submission : submissions) {

            boolean anonymous = Boolean.TRUE.equals(submission.getAnonymous());

            String respondentName = null;

            if (!anonymous && submission.getRespondent() != null) {
                respondentName = submission.getRespondent().getFullName();
            }

            FeedbackForm form = submission.getFeedbackForm();

            Double rating = getSubmissionRating(submission);

            responses.add(new RecentFeedbackResponse(
                    submission.getId(),
                    anonymous,
                    respondentName,
                    form.getTitle(),
                    form.getCategory().getName(),
                    rating,
                    null,
                    submission.getSubmittedAt()
            ));
        }

        return responses;
    }

    private Double getSubmissionRating(FeedbackSubmission submission) {

        List<FeedbackAnswer> answers =
                feedbackAnswerRepository.findBySubmissionId(submission.getId());

        double total = 0;
        int count = 0;

        for (FeedbackAnswer answer : answers) {

            QuestionType type = answer.getQuestion().getQuestionType();

            if (type == QuestionType.RATING ||
                    type == QuestionType.RATING_SCALE) {

                String answerText = answer.getAnswerText();
                if (answerText == null || answerText.isBlank()) {
                    continue;
                }

                try {
                    double value = Double.parseDouble(answerText);

                    total += value;
                    count++;

                } catch (NumberFormatException ignored) {
                }
            }
        }

        if (count == 0) {
            return null;
        }

        return total / count;
    }

    private LocalDate convertToLocalDate(Object value) {

        if (value instanceof LocalDate) {
            return (LocalDate) value;
        }

        if (value instanceof Date) {
            return ((Date) value).toLocalDate();
        }

        if (value instanceof java.sql.Timestamp) {
            return ((java.sql.Timestamp) value).toLocalDateTime().toLocalDate();
        }

        return LocalDate.parse(value.toString());
    }
}
