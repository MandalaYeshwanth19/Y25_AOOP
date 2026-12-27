
package com.example.backend.entity.feedback.submission;

import com.example.backend.entity.feedback.form.FeedbackQuestion;

import jakarta.persistence.*;

@Entity
@Table(name = "feedback_answers")
public class FeedbackAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "submission_id", nullable = false)
    private FeedbackSubmission submission;

    @ManyToOne(optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private FeedbackQuestion question;

    @Column(columnDefinition = "TEXT")
    private String answerText;

    public FeedbackAnswer() {
    }

    public Long getId() {
        return id;
    }

    public FeedbackSubmission getSubmission() {
        return submission;
    }

    public FeedbackQuestion getQuestion() {
        return question;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void assignTo(
            FeedbackSubmission submission,
            FeedbackQuestion question
    ) {
        this.submission = submission;
        this.question = question;
    }

    public void updateAnswer(String answerText) {
        this.answerText = answerText;
    }
}
