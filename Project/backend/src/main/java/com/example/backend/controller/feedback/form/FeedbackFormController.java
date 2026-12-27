
package com.example.backend.controller.feedback.form;

import com.example.backend.dto.feedback.form.FeedbackFormDetailsResponse;
import com.example.backend.dto.feedback.submission.FeedbackSubmissionResponse;
import com.example.backend.dto.feedback.submission.SubmitFeedbackRequest;
import com.example.backend.service.feedback.form.FeedbackFormService;
import com.example.backend.service.feedback.submission.FeedbackSubmissionService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/feedback-forms")
public class FeedbackFormController {

    private final FeedbackFormService feedbackFormService;
    private final FeedbackSubmissionService feedbackSubmissionService;

    public FeedbackFormController(
            FeedbackFormService feedbackFormService,
            FeedbackSubmissionService feedbackSubmissionService
    ) {
        this.feedbackFormService = feedbackFormService;
        this.feedbackSubmissionService = feedbackSubmissionService;
    }

    @GetMapping("/{formId}")
    public FeedbackFormDetailsResponse getFormDetails(
            @PathVariable Long formId
    ) {
        return feedbackFormService.getFormDetails(formId);
    }

    @PostMapping("/{formId}/submit")
    public FeedbackSubmissionResponse submitFeedback(
            @PathVariable Long formId,
            @RequestParam Long userId,
            @RequestBody SubmitFeedbackRequest request
    ) {
        return feedbackSubmissionService.submitFeedback(
                formId,
                userId,
                request
        );
    }
}
