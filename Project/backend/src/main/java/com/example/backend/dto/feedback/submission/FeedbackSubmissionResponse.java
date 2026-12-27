
package com.example.backend.dto.feedback.submission;

import java.time.LocalDateTime;

public class FeedbackSubmissionResponse {

    private Long submissionId;
    private String message;
    private String formTitle;
    private String organizationName;
    private LocalDateTime submittedAt;
    private Boolean anonymous;

    public FeedbackSubmissionResponse() {
    }

    public FeedbackSubmissionResponse(
            Long submissionId,
            String message,
            String formTitle,
            String organizationName,
            LocalDateTime submittedAt,
            Boolean anonymous
    ) {
        this.submissionId = submissionId;
        this.message = message;
        this.formTitle = formTitle;
        this.organizationName = organizationName;
        this.submittedAt = submittedAt;
        this.anonymous = anonymous;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public String getMessage() {
        return message;
    }

    public String getFormTitle() {
        return formTitle;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public Boolean getAnonymous() {
        return anonymous;
    }
}
