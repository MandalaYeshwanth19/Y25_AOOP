
package com.example.backend.entity.feedback.submission;

import com.example.backend.entity.feedback.form.FeedbackForm;
import com.example.backend.entity.user.User;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "feedback_submissions",
        indexes = {
                @Index(name = "idx_submission_form", columnList = "feedback_form_id"),
                @Index(name = "idx_submission_respondent", columnList = "respondent_id"),
                @Index(name = "idx_submission_submitted_at", columnList = "submitted_at")
        }
)
public class FeedbackSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feedback_form_id", nullable = false)
    private FeedbackForm feedbackForm;

    @ManyToOne
    @JoinColumn(name = "respondent_id")
    private User respondent;

    @Column(nullable = false)
    private Boolean anonymous = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @Column(nullable = false)
    private String status = "COMPLETED";

    public FeedbackSubmission() {
    }

    @PrePersist
    protected void onCreate() {
        if (submittedAt == null) {
            submittedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public FeedbackForm getFeedbackForm() {
        return feedbackForm;
    }

    public User getRespondent() {
        return respondent;
    }

    public Boolean getAnonymous() {
        return anonymous;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public void configureSubmission(
            FeedbackForm feedbackForm,
            User respondent,
            Boolean anonymous
    ) {
        this.feedbackForm = feedbackForm;
        this.respondent = respondent;
        this.anonymous = anonymous;
    }

    public void updateStatus(String status) {
        this.status = status;
    }
}
