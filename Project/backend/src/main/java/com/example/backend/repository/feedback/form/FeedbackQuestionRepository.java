
package com.example.backend.repository.feedback.form;

import com.example.backend.entity.feedback.form.FeedbackQuestion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FeedbackQuestionRepository
        extends JpaRepository<FeedbackQuestion, Long> {

    List<FeedbackQuestion> findByFeedbackFormIdOrderByDisplayOrderAsc(
            Long feedbackFormId
    );

    long countByFeedbackFormId(Long feedbackFormId);
}
