package com.example.backend.controller.feedback.form;

import com.example.backend.dto.feedback.form.CreateFeedbackFormRequest;
import com.example.backend.dto.feedback.form.FeedbackFormResponse;
import com.example.backend.dto.feedback.form.FeedbackFormSummaryResponse;
import com.example.backend.dto.feedback.form.FeedbackQuestionResponse;
import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.feedback.form.FeedbackQuestion;
import com.example.backend.service.feedback.form.FeedbackFormManagementService;

import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/admin/feedback-forms")
public class FeedbackFormManagementController {

    private final FeedbackFormManagementService feedbackFormManagementService;
    private final ObjectMapper objectMapper;

    public FeedbackFormManagementController(
            FeedbackFormManagementService feedbackFormManagementService,
            ObjectMapper objectMapper
    ) {
        this.feedbackFormManagementService = feedbackFormManagementService;
        this.objectMapper = objectMapper;
    }

    @GetMapping
    public List<FeedbackFormSummaryResponse> getForms(
            @RequestParam Long userId
    ) {
        return feedbackFormManagementService.getForms(userId);
    }

    @GetMapping("/{formId}")
    public FeedbackFormResponse getForm(
            @PathVariable Long formId,
            @RequestParam Long userId
    ) {
        FeedbackForm form =
                feedbackFormManagementService.getFormById(formId, userId);

        return convertToResponse(form);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FeedbackFormResponse createForm(
            @Valid @RequestBody CreateFeedbackFormRequest request,
            @RequestParam Long userId
    ) {
        FeedbackForm form = feedbackFormManagementService.createForm(
                request,
                userId
        );

        return convertToResponse(form);
    }

    @PutMapping("/{formId}")
    public FeedbackFormResponse updateForm(
            @PathVariable Long formId,
            @Valid @RequestBody CreateFeedbackFormRequest request,
            @RequestParam Long userId
    ) {
        FeedbackForm form = feedbackFormManagementService.updateForm(
                formId,
                request,
                userId
        );

        return convertToResponse(form);
    }

    private FeedbackFormResponse convertToResponse(FeedbackForm form) {

        FeedbackFormResponse response = new FeedbackFormResponse();

        response.setId(form.getId());
        response.setTitle(form.getTitle());
        response.setDescription(form.getDescription());
        response.setCategoryId(form.getCategory().getId());
        response.setCategoryName(form.getCategory().getName());
        response.setStatus(
                Boolean.TRUE.equals(form.getPublished())
                        ? "Published"
                        : "Draft"
        );
        response.setCreatedAt(form.getCreatedAt());

        List<FeedbackQuestionResponse> questions =
                form.getQuestions() == null
                        ? List.of()
                        : form.getQuestions().stream()
                        .sorted(Comparator.comparing(
                                FeedbackQuestion::getDisplayOrder
                        ))
                        .map(this::convertQuestion)
                        .toList();

        response.setQuestions(questions);

        return response;
    }

    private FeedbackQuestionResponse convertQuestion(
            FeedbackQuestion question
    ) {

        FeedbackQuestionResponse response = new FeedbackQuestionResponse();

        response.setId(question.getId());
        response.setQuestionText(question.getQuestionText());
        response.setQuestionType(question.getQuestionType());
        response.setRequired(question.getRequired());
        response.setDisplayOrder(question.getDisplayOrder());
        response.setOptions(parseOptions(question.getOptions()));

        return response;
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
            throw new IllegalStateException(
                    "Unable to read question options"
            );
        }
    }
}