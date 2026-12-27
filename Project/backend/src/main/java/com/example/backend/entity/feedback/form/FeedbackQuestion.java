
package com.example.backend.entity.feedback.form;

import com.example.backend.enums.QuestionType;
import jakarta.persistence.*;

@Entity
@Table(name = "feedback_questions")
public class FeedbackQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 1000)
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType questionType;

    @Column(nullable = false)
    private Boolean required = true;

    @Column(nullable = false)
    private Integer displayOrder;

    @Column(columnDefinition = "TEXT")
    private String options;

    @ManyToOne(optional = false)
    @JoinColumn(name = "feedback_form_id", nullable = false)
    private FeedbackForm feedbackForm;

    public FeedbackQuestion() {
    }

    public Long getId() {
        return id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public Boolean getRequired() {
        return required;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public String getOptions() {
        return options;
    }

    public FeedbackForm getFeedbackForm() {
        return feedbackForm;
    }

    public void updateDetails(
            String questionText,
            QuestionType questionType,
            Boolean required,
            Integer displayOrder,
            String options
    ) {
        this.questionText = questionText;
        this.questionType = questionType;
        this.required = required;
        this.displayOrder = displayOrder;
        this.options = options;
    }

    public void assignTo(FeedbackForm feedbackForm) {
        this.feedbackForm = feedbackForm;
    }
}
