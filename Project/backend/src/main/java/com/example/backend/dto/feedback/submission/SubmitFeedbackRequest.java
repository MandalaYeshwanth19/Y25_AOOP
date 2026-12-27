
package com.example.backend.dto.feedback.submission;

import java.util.List;

public class SubmitFeedbackRequest {

    private Boolean anonymous;
    private List<FeedbackAnswerRequest> answers;

    public SubmitFeedbackRequest() {
    }

    public SubmitFeedbackRequest(
            Boolean anonymous,
            List<FeedbackAnswerRequest> answers
    ) {
        this.anonymous = anonymous;
        this.answers = answers;
    }

    public Boolean getAnonymous() {
        return anonymous;
    }

    public void setAnonymous(Boolean anonymous) {
        this.anonymous = anonymous;
    }

    public List<FeedbackAnswerRequest> getAnswers() {
        return answers;
    }

    public void setAnswers(List<FeedbackAnswerRequest> answers) {
        this.answers = answers;
    }
}
