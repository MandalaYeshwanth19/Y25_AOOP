
package com.example.backend.service.feedback.submission;

import com.example.backend.dto.feedback.submission.FeedbackAnswerRequest;
import com.example.backend.dto.feedback.submission.FeedbackSubmissionResponse;
import com.example.backend.dto.feedback.submission.SubmitFeedbackRequest;
import com.example.backend.entity.feedback.submission.FeedbackAnswer;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.feedback.form.FeedbackQuestion;
import com.example.backend.entity.feedback.submission.FeedbackSubmission;
import com.example.backend.entity.notification.Notification;
import com.example.backend.entity.user.User;
import com.example.backend.enums.QuestionType;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.submission.FeedbackAnswerRepository;
import com.example.backend.repository.feedback.form.FeedbackFormRepository;
import com.example.backend.repository.feedback.form.FeedbackQuestionRepository;
import com.example.backend.repository.feedback.submission.FeedbackSubmissionRepository;
import com.example.backend.repository.notification.NotificationRepository;
import com.example.backend.repository.user.UserRepository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FeedbackSubmissionService {

    private final FeedbackFormRepository feedbackFormRepository;
    private final FeedbackQuestionRepository feedbackQuestionRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public FeedbackSubmissionService(
            FeedbackFormRepository feedbackFormRepository,
            FeedbackQuestionRepository feedbackQuestionRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository,
            FeedbackAnswerRepository feedbackAnswerRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository,
            ObjectMapper objectMapper
    ) {
        this.feedbackFormRepository = feedbackFormRepository;
        this.feedbackQuestionRepository = feedbackQuestionRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
        this.feedbackAnswerRepository = feedbackAnswerRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public FeedbackSubmissionResponse submitFeedback(
            Long formId,
            Long userId,
            SubmitFeedbackRequest request
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (!Boolean.TRUE.equals(user.getActive())
                || !Boolean.TRUE.equals(user.getOrganization().getActive())) {
            throw new IllegalArgumentException("User account is inactive");
        }

        if (user.getRole() != UserRole.RESPONDENT) {
            throw new IllegalArgumentException(
                    "Only respondents can submit feedback"
            );
        }

        FeedbackForm form = feedbackFormRepository.findById(formId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback form not found")
                );

        if (!form.getOrganization().getId()
                .equals(user.getOrganization().getId())) {
            throw new IllegalArgumentException(
                    "You cannot submit feedback for this organization"
            );
        }

        if (!Boolean.TRUE.equals(form.getOrganization().getActive())) {
            throw new IllegalArgumentException("Organization is inactive");
        }

        if (!Boolean.TRUE.equals(form.getPublished())) {
            throw new IllegalArgumentException(
                    "Feedback form is not available"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (form.getStartDate() != null
                && now.isBefore(form.getStartDate())) {
            throw new IllegalArgumentException(
                    "Feedback form is not available yet"
            );
        }

        if (form.getEndDate() != null
                && now.isAfter(form.getEndDate())) {
            throw new IllegalArgumentException(
                    "Feedback form has expired"
            );
        }

        boolean anonymous = Boolean.TRUE.equals(request.getAnonymous());

        if (anonymous && !Boolean.TRUE.equals(form.getAllowAnonymous())) {
            throw new IllegalArgumentException(
                    "Anonymous submissions are not allowed"
            );
        }

        if (!Boolean.TRUE.equals(form.getAllowMultipleSubmissions())
                && feedbackSubmissionRepository
                .existsByRespondentIdAndFeedbackFormId(userId, formId)) {
            throw new IllegalArgumentException(
                    "You have already submitted this form"
            );
        }

        if (request.getAnswers() == null
                || request.getAnswers().isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one answer is required"
            );
        }

        List<FeedbackQuestion> questions =
                feedbackQuestionRepository
                        .findByFeedbackFormIdOrderByDisplayOrderAsc(formId);

        Map<Long, FeedbackQuestion> questionMap = questions.stream()
                .collect(Collectors.toMap(
                        FeedbackQuestion::getId,
                        Function.identity()
                ));

        Set<Long> answeredQuestionIds = new HashSet<>();

        for (FeedbackAnswerRequest answer : request.getAnswers()) {

            if (answer.getQuestionId() == null
                    || !answeredQuestionIds.add(answer.getQuestionId())) {
                throw new IllegalArgumentException(
                        "Invalid or duplicate question answer"
                );
            }

            FeedbackQuestion question =
                    questionMap.get(answer.getQuestionId());

            if (question == null) {
                throw new IllegalArgumentException(
                        "Question does not belong to this form"
                );
            }

            validateAnswer(question, answer.getAnswerText());
        }

        for (FeedbackQuestion question : questions) {

            if (Boolean.TRUE.equals(question.getRequired())) {

                FeedbackAnswerRequest answer = request.getAnswers().stream()
                        .filter(item ->
                                question.getId().equals(item.getQuestionId())
                        )
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Please answer all required questions"
                                )
                        );

                if (answer.getAnswerText() == null
                        || answer.getAnswerText().isBlank()) {
                    throw new IllegalArgumentException(
                            "Please answer all required questions"
                    );
                }
            }
        }

        FeedbackSubmission submission = new FeedbackSubmission();

        submission.configureSubmission(
                form,
                anonymous ? null : user,
                anonymous
        );
        submission.updateStatus("COMPLETED");

        FeedbackSubmission savedSubmission =
                feedbackSubmissionRepository.save(submission);

        List<FeedbackAnswer> answers = request.getAnswers().stream()
                .map(answerRequest -> {
                    FeedbackAnswer answer = new FeedbackAnswer();
                    answer.assignTo(
                            savedSubmission,
                            questionMap.get(answerRequest.getQuestionId())
                    );
                    answer.updateAnswer(answerRequest.getAnswerText());
                    return answer;
                })
                .toList();

        feedbackAnswerRepository.saveAll(answers);

        try {
            List<User> admins = userRepository.findByOrganization(form.getOrganization()).stream()
                    .filter(u -> u.getRole() == UserRole.ADMIN
                            && Boolean.TRUE.equals(u.getActive()))
                    .toList();

            for (User admin : admins) {
                Notification notification = new Notification();
                notification.configure(
                        "New Feedback Response",
                        String.format(
                                "A new response was submitted for '%s'%s.",
                                form.getTitle(),
                                anonymous ? " (Anonymous)" : " by " + user.getFullName()
                        ),
                        admin,
                        form.getOrganization()
                );
                notificationRepository.save(notification);
            }
        } catch (Exception ignored) {
        }

        return new FeedbackSubmissionResponse(
                savedSubmission.getId(),
                "Feedback submitted successfully",
                form.getTitle(),
                form.getOrganization().getName(),
                savedSubmission.getSubmittedAt(),
                anonymous
        );
    }

    private void validateAnswer(
            FeedbackQuestion question,
            String answerText
    ) {
        if (answerText == null || answerText.isBlank()) {
            return;
        }

        QuestionType type = question.getQuestionType();

        if (type == QuestionType.MULTIPLE_CHOICE
                || type == QuestionType.CHECKBOX) {

            List<String> options = parseOptions(question.getOptions());

            if (type == QuestionType.CHECKBOX) {
                List<String> selectedOptions;

                try {
                    selectedOptions = objectMapper.readValue(
                            answerText,
                            new TypeReference<List<String>>() {}
                    );
                } catch (Exception exception) {
                    throw new IllegalArgumentException(
                            "Invalid checkbox answer format"
                    );
                }

                if (!options.containsAll(selectedOptions)) {
                    throw new IllegalArgumentException(
                            "Invalid checkbox selection"
                    );
                }

            } else if (!options.contains(answerText)) {
                throw new IllegalArgumentException(
                        "Invalid answer option"
                );
            }
        }

        if (type == QuestionType.YES_NO
                && !answerText.equalsIgnoreCase("Yes")
                && !answerText.equalsIgnoreCase("No")) {
            throw new IllegalArgumentException(
                    "Answer must be Yes or No"
            );
        }

        if (type == QuestionType.RATING
                || type == QuestionType.RATING_SCALE) {
            try {
                int rating = Integer.parseInt(answerText);

                if (rating < 1 || rating > 5) {
                    throw new IllegalArgumentException(
                            "Rating must be between 1 and 5"
                    );
                }
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException(
                        "Rating must be a valid number"
                );
            }
        }
    }

    private List<String> parseOptions(String options) {

        if (options == null || options.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(
                    options,
                    new TypeReference<List<String>>() {}
            );
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Unable to read question options"
            );
        }
    }
}
