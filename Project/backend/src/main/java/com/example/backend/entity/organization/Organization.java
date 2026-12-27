
package com.example.backend.entity.organization;

import com.example.backend.enums.OrganizationType;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String organizationCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrganizationType organizationType;

    @Column(length = 255)
    private String email;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 30)
    private String phone;

    @Column(length = 500)
    private String website;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private Boolean active = true;

    public Organization() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (organizationCode == null || organizationCode.isBlank()) {
            organizationCode = generateDefaultCode();
        }
    }

    private String generateDefaultCode() {
        String prefix = "FB";
        if (name != null && !name.isBlank()) {
            String clean = name.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
            if (!clean.isEmpty()) {
                prefix = clean.substring(0, Math.min(clean.length(), 4));
            }
        }
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }

    public void configureOrganization(
            String name,
            String organizationCode,
            OrganizationType organizationType
    ) {
        this.name = name;
        this.organizationCode = organizationCode;
        this.organizationType = organizationType;
    }

    public void updateDetails(
            String name,
            OrganizationType organizationType,
            String email,
            String description,
            String phone,
            String website
    ) {
        this.name = name;
        this.organizationType = organizationType;
        this.email = email;
        this.description = description;
        this.phone = phone;
        this.website = website;
    }

    public void updateOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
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

    public String getName() {
        return name;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public OrganizationType getOrganizationType() {
        return organizationType;
    }

    public String getEmail() {
        return email;
    }

    public String getDescription() {
        return description;
    }

    public String getPhone() {
        return phone;
    }

    public String getWebsite() {
        return website;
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
}
