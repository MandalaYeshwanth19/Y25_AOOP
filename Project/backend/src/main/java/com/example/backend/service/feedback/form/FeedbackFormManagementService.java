
package com.example.backend.service.feedback.form;

import com.example.backend.dto.feedback.form.CreateFeedbackFormRequest;
import com.example.backend.dto.feedback.form.FeedbackQuestionRequest;
import com.example.backend.dto.feedback.form.FeedbackFormSummaryResponse;
import com.example.backend.entity.feedback.category.FeedbackCategory;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.feedback.form.FeedbackQuestion;
import com.example.backend.entity.user.User;
import com.example.backend.enums.QuestionType;
import com.example.backend.enums.UserRole;
import com.example.backend.repository.feedback.submission.FeedbackAnswerRepository;
import com.example.backend.repository.feedback.category.FeedbackCategoryRepository;
import com.example.backend.repository.feedback.form.FeedbackFormRepository;
import com.example.backend.repository.feedback.form.FeedbackQuestionRepository;
import com.example.backend.repository.feedback.submission.FeedbackSubmissionRepository;
import com.example.backend.repository.user.UserRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FeedbackFormManagementService {

    private final FeedbackFormRepository feedbackFormRepository;
    private final FeedbackQuestionRepository feedbackQuestionRepository;
    private final FeedbackCategoryRepository feedbackCategoryRepository;
    private final FeedbackAnswerRepository feedbackAnswerRepository;
    private final FeedbackSubmissionRepository feedbackSubmissionRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public FeedbackFormManagementService(
            FeedbackFormRepository feedbackFormRepository,
            FeedbackQuestionRepository feedbackQuestionRepository,
            FeedbackCategoryRepository feedbackCategoryRepository,
            FeedbackAnswerRepository feedbackAnswerRepository,
            FeedbackSubmissionRepository feedbackSubmissionRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper
    ) {
        this.feedbackFormRepository = feedbackFormRepository;
        this.feedbackQuestionRepository = feedbackQuestionRepository;
        this.feedbackCategoryRepository = feedbackCategoryRepository;
        this.feedbackAnswerRepository = feedbackAnswerRepository;
        this.feedbackSubmissionRepository = feedbackSubmissionRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public FeedbackForm createForm(
            CreateFeedbackFormRequest request,
            Long userId
    ) {
        User user = getAdmin(userId);

        FeedbackCategory category = feedbackCategoryRepository
                .findByIdAndOrganizationAndActiveTrue(
                        request.getCategoryId(),
                        user.getOrganization()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid feedback category")
                );

        boolean published = isPublished(request.getStatus());

        if (published && (request.getQuestions() == null
                || request.getQuestions().isEmpty())) {
            throw new IllegalArgumentException(
                    "A published form must contain at least one question"
            );
        }

        FeedbackForm form = new FeedbackForm();

        form.setTitle(request.getTitle().trim());
        form.setDescription(request.getDescription().trim());
        form.setCategory(category);
        form.setOrganization(user.getOrganization());
        form.setCreatedBy(user);
        form.setPublished(published);

        FeedbackForm savedForm = feedbackFormRepository.save(form);

        List<FeedbackQuestion> questions = new ArrayList<>();

        if (request.getQuestions() != null) {
            for (FeedbackQuestionRequest questionRequest : request.getQuestions()) {
                FeedbackQuestion question = new FeedbackQuestion();

                updateQuestion(question, questionRequest, savedForm);

                questions.add(question);
            }
        }

        savedForm.replaceQuestions(questions);
        feedbackQuestionRepository.saveAll(questions);

        return savedForm;
    }

    @Transactional
    public FeedbackForm updateForm(
            Long formId,
            CreateFeedbackFormRequest request,
            Long userId
    ) {
        User user = getAdmin(userId);

        FeedbackForm form = feedbackFormRepository
                .findByIdAndOrganization(
                        formId,
                        user.getOrganization()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback form not found")
                );

        FeedbackCategory category = feedbackCategoryRepository
                .findByIdAndOrganizationAndActiveTrue(
                        request.getCategoryId(),
                        user.getOrganization()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid feedback category")
                );

        boolean published = isPublished(request.getStatus());

        List<FeedbackQuestion> existingQuestions =
                feedbackQuestionRepository
                        .findByFeedbackFormIdOrderByDisplayOrderAsc(formId);

        if (published && request.getQuestions() != null
                && request.getQuestions().isEmpty()) {
            throw new IllegalArgumentException(
                    "A published form must contain at least one question"
            );
        }

        if (request.getQuestions() != null
                && hasQuestionChanges(existingQuestions, request.getQuestions())) {

            boolean hasAnswers = existingQuestions.stream()
                    .anyMatch(question ->
                            feedbackAnswerRepository.countByQuestionId(
                                    question.getId()
                            ) > 0
                    );

            if (hasAnswers) {
                throw new IllegalArgumentException(
                        "Questions cannot be modified after responses have been submitted"
                );
            }
        }

        form.setTitle(request.getTitle().trim());
        form.setDescription(request.getDescription().trim());
        form.setCategory(category);
        form.setPublished(published);

        FeedbackForm savedForm = feedbackFormRepository.save(form);

        if (request.getQuestions() == null) {
            return savedForm;
        }

        Map<Long, FeedbackQuestion> existingQuestionMap =
                existingQuestions.stream()
                        .collect(Collectors.toMap(
                                FeedbackQuestion::getId,
                                Function.identity()
                        ));

        Set<Long> retainedQuestionIds = new HashSet<>();
        List<FeedbackQuestion> updatedQuestions = new ArrayList<>();

        for (FeedbackQuestionRequest questionRequest : request.getQuestions()) {

            FeedbackQuestion question;

            if (questionRequest.getId() != null) {
                question = existingQuestionMap.get(questionRequest.getId());

                if (question == null) {
                    throw new IllegalArgumentException(
                            "Invalid question ID for this feedback form"
                    );
                }

                retainedQuestionIds.add(question.getId());
            } else {
                question = new FeedbackQuestion();
            }

            updateQuestion(question, questionRequest, savedForm);
            updatedQuestions.add(question);
        }

        List<FeedbackQuestion> removedQuestions = existingQuestions.stream()
                .filter(question ->
                        !retainedQuestionIds.contains(question.getId())
                )
                .toList();

        feedbackQuestionRepository.deleteAll(removedQuestions);

        savedForm.replaceQuestions(updatedQuestions);
        feedbackQuestionRepository.saveAll(updatedQuestions);

        return savedForm;
    }

    @Transactional(readOnly = true)
    public List<FeedbackFormSummaryResponse> getForms(Long userId) {

        User admin = getAdmin(userId);

        List<FeedbackForm> forms =
                feedbackFormRepository.findByOrganization(
                        admin.getOrganization()
                );

        if (forms.isEmpty()) {
            return List.of();
        }

        List<Long> formIds = forms.stream()
                .map(FeedbackForm::getId)
                .toList();

        List<Object[]> countResults =
                feedbackSubmissionRepository.countSubmissionsByFormIds(
                        formIds
                );

        Map<Long, Long> responseCounts = new HashMap<>();

        for (Object[] result : countResults) {
            Long formId = ((Number) result[0]).longValue();
            Long count = ((Number) result[1]).longValue();

            responseCounts.put(formId, count);
        }

        LocalDateTime now = LocalDateTime.now();

        return forms.stream()
                .map(form -> {

                    String status;

                    if (!Boolean.TRUE.equals(form.getPublished())) {
                        status = "Draft";
                    } else if (form.getEndDate() != null
                            && form.getEndDate().isBefore(now)) {
                        status = "Closed";
                    } else {
                        status = "Published";
                    }

                    return new FeedbackFormSummaryResponse(
                            form.getId(),
                            form.getTitle(),
                            form.getCategory().getName(),
                            form.getCreatedAt(),
                            responseCounts.getOrDefault(form.getId(), 0L),
                            status
                    );
                })
                .toList();
    }

    private boolean hasQuestionChanges(
            List<FeedbackQuestion> existingQuestions,
            List<FeedbackQuestionRequest> requestedQuestions
    ) {
        if (existingQuestions.size() != requestedQuestions.size()) {
            return true;
        }

        Map<Long, FeedbackQuestion> existingMap =
                existingQuestions.stream()
                        .collect(Collectors.toMap(
                                FeedbackQuestion::getId,
                                Function.identity()
                        ));

        for (FeedbackQuestionRequest request : requestedQuestions) {

            if (request.getId() == null) {
                return true;
            }

            FeedbackQuestion existing = existingMap.get(request.getId());

            if (existing == null) {
                return true;
            }

            if (!existing.getQuestionText().equals(request.getPrompt())
                    || existing.getQuestionType()
                    != convertQuestionType(request.getType())
                    || !existing.getRequired().equals(request.getRequired())
                    || !existing.getDisplayOrder().equals(request.getOrder())
                    || !java.util.Objects.equals(
                    existing.getOptions(),
                    convertOptions(request.getOptions())
            )) {
                return true;
            }
        }

        return false;
    }

    private User getAdmin(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found")
                );

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new IllegalArgumentException("User account is inactive");
        }

        if (!Boolean.TRUE.equals(user.getOrganization().getActive())) {
            throw new IllegalArgumentException("Organization is inactive");
        }

        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException(
                    "Only administrators can manage feedback forms"
            );
        }

        return user;
    }

    private void updateQuestion(
            FeedbackQuestion question,
            FeedbackQuestionRequest request,
            FeedbackForm form
    ) {
        if (request.getPrompt() == null || request.getPrompt().isBlank()) {
            throw new IllegalArgumentException("Question text is required");
        }

        if (request.getOrder() == null || request.getOrder() < 1) {
            throw new IllegalArgumentException("Invalid question order");
        }

        question.updateDetails(
                request.getPrompt().trim(),
                convertQuestionType(request.getType()),
                request.getRequired() == null
                        ? true
                        : request.getRequired(),
                request.getOrder(),
                convertOptions(request.getOptions())
        );

        question.assignTo(form);

        validateQuestionOptions(question);
    }

    private void validateQuestionOptions(FeedbackQuestion question) {

        QuestionType type = question.getQuestionType();

        if (type == QuestionType.MULTIPLE_CHOICE
                || type == QuestionType.CHECKBOX) {

            if (question.getOptions() == null) {
                throw new IllegalArgumentException(
                        "Question options are required"
                );
            }

            try {
                List<String> options = objectMapper.readValue(
                        question.getOptions(),
                        objectMapper.getTypeFactory()
                                .constructCollectionType(List.class, String.class)
                );

                if (options.size() < 2
                        || options.stream().anyMatch(
                        option -> option == null || option.isBlank()
                )) {
                    throw new IllegalArgumentException(
                            "Multiple-choice and checkbox questions require at least two valid options"
                    );
                }

            } catch (JacksonException exception) {
                throw new IllegalArgumentException(
                        "Invalid question options"
                );
            }
        }
    }

    private QuestionType convertQuestionType(String type) {

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Question type is required");
        }

        String normalizedType = type.trim()
                .toUpperCase()
                .replace("-", "_");

        if (normalizedType.equals("STAR_RATING")) {
            normalizedType = "RATING";
        }

        try {
            return QuestionType.valueOf(normalizedType);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Unsupported question type: " + type
            );
        }
    }

    @Transactional(readOnly = true)
    public FeedbackForm getFormById(Long formId, Long userId) {
        User user = getAdmin(userId);

        FeedbackForm form = feedbackFormRepository
                .findByIdAndOrganization(
                        formId,
                        user.getOrganization()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback form not found")
                );

        if (form.getQuestions() != null) {
            form.getQuestions().size();
        }

        return form;
    }

    private String convertOptions(List<String> options) {

        if (options == null || options.isEmpty()) {
            return null;
        }

        try {
            return objectMapper.writeValueAsString(options);
        } catch (JacksonException exception) {
            throw new IllegalArgumentException(
                    "Unable to process question options"
            );
        }
    }

    private boolean isPublished(String status) {

        if (status == null) {
            throw new IllegalArgumentException("Form status is required");
        }

        if (status.equalsIgnoreCase("Published")) {
            return true;
        }

        if (status.equalsIgnoreCase("Draft")) {
            return false;
        }

        throw new IllegalArgumentException(
                "Form status must be Draft or Published"
        );
    }
}
