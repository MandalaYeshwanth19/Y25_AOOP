
package com.example.backend.dto.settings;

public class AdminProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private String organizationName;
    private boolean emailNotifications;
    private boolean feedbackReminders;

    public AdminProfileResponse() {
    }

    public AdminProfileResponse(
            Long id,
            String name,
            String email,
            String role,
            String organizationName,
            boolean emailNotifications,
            boolean feedbackReminders
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.organizationName = organizationName;
        this.emailNotifications = emailNotifications;
        this.feedbackReminders = feedbackReminders;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public boolean isEmailNotifications() {
        return emailNotifications;
    }

    public void setEmailNotifications(boolean emailNotifications) {
        this.emailNotifications = emailNotifications;
    }

    public boolean isFeedbackReminders() {
        return feedbackReminders;
    }

    public void setFeedbackReminders(boolean feedbackReminders) {
        this.feedbackReminders = feedbackReminders;
    }
}
