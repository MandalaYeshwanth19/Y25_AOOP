
package com.example.backend.service.reports;

import com.example.backend.dto.reports.AdminReportResponse;
import com.example.backend.dto.reports.CategoryComparisonResponse;
import com.example.backend.dto.reports.RatingTrendResponse;
import com.example.backend.dto.reports.ReportSummaryResponse;
import com.example.backend.entity.feedback.submission.FeedbackAnswer;
import com.example.backend.entity.feedback.submission.FeedbackSubmission;
import com.example.backend.entity.organization.Organization;
import com.example.backend.entity.user.User;
import com.example.backend.enums.QuestionType;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.submission.FeedbackAnswerRepository;
import com.example.backend.repository.feedback.submission.FeedbackSubmissionRepository;
import com.example.backend.repository.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminReportService {

    private final UserRepository userRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;

    public AdminReportService(
            UserRepository userRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository,
            FeedbackAnswerRepository feedbackAnswerRepository
    ) {
        this.userRepository = userRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
        this.feedbackAnswerRepository = feedbackAnswerRepository;
    }

    @Transactional(readOnly = true)
    public AdminReportResponse getReport(
            Long userId,
            String dateRange,
            String categoryId,
            String formId
    ) {
        User admin = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Administrator not found")
                );

        if (!admin.isActive() || admin.getRole() != UserRole.ADMIN) {
            throw new IllegalStateException("Access denied");
        }

        Organization organization = admin.getOrganization();

        if (organization == null || !organization.isActive()) {
            throw new IllegalStateException("Invalid organization");
        }

        validateDateRange(dateRange);

        Long selectedCategoryId = parseFilterId(categoryId);
        Long selectedFormId = parseFilterId(formId);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = getStartDate(dateRange, now);

        List<FeedbackSubmission> submissions =
                feedbackSubmissionRepository.findFilteredSubmissions(
                        organization.getId(),
                        selectedFormId,
                        selectedCategoryId,
                        startDate,
                        null
                )
                        .stream()
                        .filter(submission ->
                                submission.getSubmittedAt() != null &&
                                        !submission.getSubmittedAt().isAfter(now)
                        )
                        .toList();

        Map<Long, Double> submissionRatings = submissions.stream()
                .collect(Collectors.toMap(
                        FeedbackSubmission::getId,
                        this::calculateSubmissionRating
                ));

        List<Double> validRatings = submissionRatings.values()
                .stream()
                .filter(rating -> rating >= 1 && rating <= 5)
                .toList();

        double averageRating = calculateAverageRating(validRatings);

        long positiveCount = 0;
        long neutralCount = 0;
        long negativeCount = 0;

        int positivePercentage = submissions.isEmpty()
                ? 0
                : (int) Math.round(
                (positiveCount * 100.0) / submissions.size()
        );

        ReportSummaryResponse summary = new ReportSummaryResponse(
                (long) submissions.size(),
                averageRating,
                positivePercentage
        );

        AdminReportResponse.SentimentDistribution sentiment =
                new AdminReportResponse.SentimentDistribution(
                        positiveCount,
                        neutralCount,
                        negativeCount
                );

        return new AdminReportResponse(
                summary,
                buildRatingTrend(submissions, submissionRatings, now),
                sentiment,
                buildCategoryComparison(submissions, submissionRatings)
        );
    }

    private double calculateAverageRating(Collection<Double> ratings) {
        return ratings.isEmpty()
                ? 0.0
                : ratings.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    private Double calculateSubmissionRating(
            FeedbackSubmission submission
    ) {
        List<FeedbackAnswer> answers =
                feedbackAnswerRepository.findBySubmissionId(submission.getId());

        List<Double> ratings = answers.stream()
                .filter(answer ->
                        answer.getQuestion() != null &&
                                (answer.getQuestion().getQuestionType() ==
                                        QuestionType.RATING ||
                                        answer.getQuestion().getQuestionType() ==
                                                QuestionType.RATING_SCALE)
                )
                .map(FeedbackAnswer::getAnswerText)
                .map(this::parseRating)
                .filter(rating -> rating >= 1 && rating <= 5)
                .toList();

        return calculateAverageRating(ratings);
    }

    private double parseRating(String answer) {
        if (answer == null || answer.isBlank()) {
            return 0.0;
        }

        try {
            return Double.parseDouble(answer.trim());
        } catch (NumberFormatException exception) {
            return 0.0;
        }
    }

    private List<RatingTrendResponse> buildRatingTrend(
            List<FeedbackSubmission> submissions,
            Map<Long, Double> submissionRatings,
            LocalDateTime now
    ) {
        List<RatingTrendResponse> trend = new ArrayList<>();

        YearMonth currentMonth = YearMonth.from(now);

        for (int offset = 5; offset >= 0; offset--) {
            YearMonth month = currentMonth.minusMonths(offset);

            List<FeedbackSubmission> monthSubmissions = submissions.stream()
                    .filter(submission ->
                            YearMonth.from(submission.getSubmittedAt())
                                    .equals(month)
                    )
                    .toList();

            List<Double> ratings = monthSubmissions.stream()
                    .map(submission ->
                            submissionRatings.getOrDefault(
                                    submission.getId(),
                                    0.0
                            )
                    )
                    .filter(rating -> rating >= 1 && rating <= 5)
                    .toList();

            double average = calculateAverageRating(ratings);

            String label = month.getMonth()
                    .getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            trend.add(new RatingTrendResponse(
                    label,
                    (long) monthSubmissions.size(),
                    average
            ));
        }

        return trend;
    }

    private List<CategoryComparisonResponse> buildCategoryComparison(
            List<FeedbackSubmission> submissions,
            Map<Long, Double> submissionRatings
    ) {
        Map<Long, List<FeedbackSubmission>> groupedSubmissions =
                submissions.stream()
                        .filter(submission ->
                                submission.getFeedbackForm().getCategory() != null
                        )
                        .collect(Collectors.groupingBy(
                                submission -> submission.getFeedbackForm()
                                        .getCategory().getId()
                        ));

        return groupedSubmissions.entrySet()
                .stream()
                .map(entry -> {
                    List<FeedbackSubmission> categorySubmissions =
                            entry.getValue();

                    var category = categorySubmissions.get(0)
                            .getFeedbackForm().getCategory();

                    List<Double> ratings = categorySubmissions.stream()
                            .map(submission ->
                                    submissionRatings.getOrDefault(
                                            submission.getId(),
                                            0.0
                                    )
                            )
                            .filter(rating -> rating >= 1 && rating <= 5)
                            .toList();

                    double average = calculateAverageRating(ratings);

                    return new CategoryComparisonResponse(
                            category.getId(),
                            category.getName(),
                            (long) categorySubmissions.size(),
                            average
                    );
                })
                .sorted(Comparator.comparing(
                        CategoryComparisonResponse::getName
                ))
                .toList();
    }

    private void validateDateRange(String dateRange) {
        if (dateRange == null ||
                !(dateRange.equals("6m") ||
                        dateRange.equals("30d") ||
                        dateRange.equals("1y"))) {
            throw new IllegalArgumentException("Invalid date range");
        }
    }

    private Long parseFilterId(String value) {
        if (value == null ||
                value.isBlank() ||
                value.equalsIgnoreCase("all")) {
            return null;
        }

        try {
            long id = Long.parseLong(value);

            if (id <= 0) {
                throw new IllegalArgumentException("Invalid filter ID");
            }

            return id;
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid filter ID");
        }
    }

    private LocalDateTime getStartDate(
            String dateRange,
            LocalDateTime now
    ) {
        return switch (dateRange) {
            case "30d" -> now.minusDays(30).toLocalDate().atStartOfDay();
            case "1y" -> now.minusYears(1).toLocalDate().atStartOfDay();
            case "6m" -> now.minusMonths(5)
                    .withDayOfMonth(1)
                    .toLocalDate()
                    .atStartOfDay();
            default -> null;
        };
    }
}
