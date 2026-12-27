
package com.example.backend.service.feedback.form;

import com.example.backend.dto.feedback.form.FeedbackFormDetailsResponse;
import com.example.backend.dto.feedback.form.FeedbackQuestionResponse;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.feedback.form.FeedbackQuestion;
import com.example.backend.repository.feedback.form.FeedbackFormRepository;
import com.example.backend.repository.feedback.form.FeedbackQuestionRepository;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class FeedbackFormService {

    private final FeedbackFormRepository feedbackFormRepository;
    private final FeedbackQuestionRepository feedbackQuestionRepository;
    private final ObjectMapper objectMapper;

    public FeedbackFormService(
            FeedbackFormRepository feedbackFormRepository,
            FeedbackQuestionRepository feedbackQuestionRepository,
            ObjectMapper objectMapper
    ) {
        this.feedbackFormRepository = feedbackFormRepository;
        this.feedbackQuestionRepository = feedbackQuestionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public FeedbackFormDetailsResponse getFormDetails(Long formId) {

        FeedbackForm form = feedbackFormRepository.findById(formId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Feedback form not found")
                );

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

        List<FeedbackQuestionResponse> questions =
                feedbackQuestionRepository
                        .findByFeedbackFormIdOrderByDisplayOrderAsc(formId)
                        .stream()
                        .map(this::convertToQuestionResponse)
                        .toList();

        return new FeedbackFormDetailsResponse(
                form.getId(),
                form.getTitle(),
                form.getDescription(),
                form.getCategory().getName(),
                form.getEstimatedTime(),
                form.getOrganization().getName(),
                form.getAllowAnonymous(),
                questions
        );
    }

    private FeedbackQuestionResponse convertToQuestionResponse(
            FeedbackQuestion question
    ) {

        List<String> options = parseOptions(question.getOptions());

        return new FeedbackQuestionResponse(
                question.getId(),
                question.getQuestionText(),
                question.getQuestionType(),
                question.getRequired(),
                question.getDisplayOrder(),
                options
        );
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
        } catch (JacksonException exception) {
            return Arrays.stream(options.split(","))
                    .map(String::trim)
                    .filter(option -> !option.isEmpty())
                    .toList();
        }
    }
}
