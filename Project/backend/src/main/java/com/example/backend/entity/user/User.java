
package com.example.backend.entity.user;

import com.example.backend.entity.organization.Organization;
import com.example.backend.enums.UserRole;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private Boolean emailNotifications = true;

    @Column(nullable = false)
    private Boolean feedbackReminders = true;

    public User() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public void configureAccount(
            String fullName,
            String email,
            String password,
            UserRole role,
            Organization organization,
            Boolean active
    ) {
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.organization = organization;
        this.active = active;
    }

    public void updateProfile(String fullName, String email) {
        this.fullName = fullName;
        this.email = email;
    }

    public void updateFullName(String fullName) {
        this.fullName = fullName;
    }

    public void changePassword(String password) {
        this.password = password;
    }

    public void updateAccountDetails(
            String fullName,
            String email,
            UserRole role,
            Boolean active
    ) {
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.active = active;
    }

    public void updateNotificationPreferences(
            Boolean emailNotifications,
            Boolean feedbackReminders
    ) {
        this.emailNotifications = emailNotifications;
        this.feedbackReminders = feedbackReminders;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    public Organization getOrganization() {
        return organization;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Boolean getActive() {
        return active;
    }

    public boolean isActive() {
        return Boolean.TRUE.equals(active);
    }

    public Boolean getEmailNotifications() {
        return emailNotifications;
    }

    public Boolean getFeedbackReminders() {
        return feedbackReminders;
    }
}
