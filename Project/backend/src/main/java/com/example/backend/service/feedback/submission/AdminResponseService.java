
package com.example.backend.service.feedback.submission;

import com.example.backend.dto.feedback.submission.AdminResponseDetails;
import com.example.backend.dto.feedback.submission.AdminResponseSummary;
import com.example.backend.dto.feedback.submission.FeedbackAnswerDetails;
import com.example.backend.entity.feedback.submission.FeedbackAnswer;
import com.example.backend.entity.feedback.form.FeedbackForm;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AdminResponseService {

    private final UserRepository userRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;

    public AdminResponseService(
            UserRepository userRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository,
            FeedbackAnswerRepository feedbackAnswerRepository
    ) {
        this.userRepository = userRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
        this.feedbackAnswerRepository = feedbackAnswerRepository;
    }

    @Transactional(readOnly = true)
    public List<AdminResponseSummary> getResponses(
            Long userId,
            Long formId,
            Long categoryId,
            String dateRange,
            String search
    ) {

        User admin = getActiveAdmin(userId);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startDate = getStartDate(dateRange, now);

        List<FeedbackSubmission> submissions =
                feedbackSubmissionRepository.findFilteredSubmissions(
                        admin.getOrganization().getId(),
                        formId,
                        categoryId,
                        startDate,
                        startDate == null ? null : now
                );

        String searchValue = search == null
                ? ""
                : search.trim().toLowerCase(Locale.ROOT);

        List<AdminResponseSummary> responses = new ArrayList<>();

        for (FeedbackSubmission submission : submissions) {

            AdminResponseSummary response = convertToSummary(submission);

            if (matchesSearch(response, searchValue)) {
                responses.add(response);
            }
        }

        return responses;
    }

    @Transactional(readOnly = true)
    public AdminResponseDetails getResponseDetails(
            Long userId,
            Long submissionId
    ) {

        User admin = getActiveAdmin(userId);

        FeedbackSubmission submission =
                feedbackSubmissionRepository.findByIdAndOrganizationId(
                        submissionId,
                        admin.getOrganization().getId()
                ).orElseThrow(
                        () -> new IllegalArgumentException(
                                "Feedback submission not found"
                        )
                );

        AdminResponseSummary summary = convertToSummary(submission);

        List<FeedbackAnswer> answers =
                feedbackAnswerRepository.findBySubmissionId(submissionId);

        answers.sort(
                Comparator.comparingInt(
                        answer -> answer.getQuestion().getDisplayOrder()
                )
        );

        List<FeedbackAnswerDetails> answerDetails = new ArrayList<>();

        for (FeedbackAnswer answer : answers) {

            answerDetails.add(new FeedbackAnswerDetails(
                    answer.getId(),
                    answer.getQuestion().getId(),
                    answer.getQuestion().getQuestionText(),
                    answer.getQuestion().getQuestionType().name(),
                    answer.getAnswerText()
            ));
        }

        return new AdminResponseDetails(
                summary.getId(),
                summary.getFormId(),
                summary.getIsAnonymous(),
                summary.getRespondentName(),
                summary.getFormTitle(),
                summary.getCategoryId(),
                summary.getCategory(),
                summary.getRating(),
                summary.getSentiment(),
                summary.getSubmittedAt(),
                answerDetails
        );
    }

    private User getActiveAdmin(Long userId) {

        User admin = userRepository.findById(userId)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Administrator not found"
                        )
                );

        if (!Boolean.TRUE.equals(admin.getActive())) {
            throw new IllegalArgumentException(
                    "Administrator account is inactive"
            );
        }

        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Access denied"
            );
        }

        Organization organization = admin.getOrganization();

        if (organization == null ||
                !Boolean.TRUE.equals(organization.getActive())) {
            throw new IllegalArgumentException(
                    "Organization is inactive"
            );
        }

        return admin;
    }

    private LocalDateTime getStartDate(
            String dateRange,
            LocalDateTime now
    ) {

        if (dateRange == null || dateRange.equalsIgnoreCase("all")) {
            return null;
        }

        return switch (dateRange.toLowerCase(Locale.ROOT)) {
            case "7d" -> now.minusDays(7);
            case "30d" -> now.minusDays(30);
            case "90d" -> now.minusDays(90);
            default -> throw new IllegalArgumentException(
                    "Invalid date range. Use 7d, 30d, 90d or all"
            );
        };
    }

    private AdminResponseSummary convertToSummary(
            FeedbackSubmission submission
    ) {

        boolean anonymous =
                Boolean.TRUE.equals(submission.getAnonymous());

        String respondentName = null;

        if (!anonymous && submission.getRespondent() != null) {
            respondentName =
                    submission.getRespondent().getFullName();
        }

        FeedbackForm form = submission.getFeedbackForm();

        return new AdminResponseSummary(
                submission.getId(),
                form.getId(),
                anonymous,
                respondentName,
                form.getTitle(),
                form.getCategory().getId(),
                form.getCategory().getName(),
                calculateRating(submission.getId()),
                null,
                submission.getSubmittedAt()
        );
    }

    private Double calculateRating(Long submissionId) {

        List<FeedbackAnswer> answers =
                feedbackAnswerRepository.findBySubmissionId(submissionId);

        double total = 0;
        int count = 0;

        for (FeedbackAnswer answer : answers) {

            QuestionType type =
                    answer.getQuestion().getQuestionType();

            if (type == QuestionType.RATING ||
                    type == QuestionType.RATING_SCALE) {

                try {
                    double rating = Double.parseDouble(
                            answer.getAnswerText()
                    );

                    total += rating;
                    count++;

                } catch (NumberFormatException | NullPointerException ignored) {
                }
            }
        }

        if (count == 0) {
            return null;
        }

        return Math.round((total / count) * 100.0) / 100.0;
    }

    private boolean matchesSearch(
            AdminResponseSummary response,
            String search
    ) {

        if (search.isEmpty()) {
            return true;
        }

        return contains(response.getRespondentName(), search)
                || contains(response.getFormTitle(), search)
                || contains(response.getCategory(), search)
                || contains(response.getSentiment(), search);
    }

    private boolean contains(String value, String search) {

        return value != null &&
                value.toLowerCase(Locale.ROOT).contains(search);
    }
}
