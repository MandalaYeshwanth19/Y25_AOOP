
package com.example.backend.dto.settings;

public class NotificationPreferencesRequest {

    private Boolean emailNotifications;
    private Boolean feedbackReminders;

    public NotificationPreferencesRequest() {
    }

    public Boolean getEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(Boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public Boolean getFeedbackReminders() {
        return feedbackReminders;
    }

    public void setFeedbackReminders(Boolean feedbackReminders) {
        this.feedbackReminders = feedbackReminders;
    }
}
