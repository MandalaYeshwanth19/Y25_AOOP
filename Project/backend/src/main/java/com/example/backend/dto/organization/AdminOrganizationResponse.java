
package com.example.backend.dto.organization;

import java.time.LocalDateTime;

public class AdminOrganizationResponse {

    private Long id;
    private String name;
    private String type;
    private String email;
    private String description;
    private String phone;
    private String website;
    private String status;
    private String organizationCode;
    private long userCount;
    private long activeFormCount;
    private LocalDateTime createdAt;

    public AdminOrganizationResponse() {
    }

    public AdminOrganizationResponse(
            Long id,
            String name,
            String type,
            String email,
            String description,
            String phone,
            String website,
            String status,
            String organizationCode,
            long userCount,
            long activeFormCount,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.email = email;
        this.description = description;
        this.phone = phone;
        this.website = website;
        this.status = status;
        this.organizationCode = organizationCode;
        this.userCount = userCount;
        this.activeFormCount = activeFormCount;
        this.createdAt = createdAt;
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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
    }

    public long getUserCount() {
        return userCount;
    }

    public void setUserCount(long userCount) {
        this.userCount = userCount;
    }

    public long getActiveFormCount() {
        return activeFormCount;
    }

    public void setActiveFormCount(long activeFormCount) {
        this.activeFormCount = activeFormCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
