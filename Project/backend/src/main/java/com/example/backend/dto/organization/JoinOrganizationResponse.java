
package com.example.backend.dto.organization;

public class JoinOrganizationResponse {

    private String message;
    private String fullName;
    private String email;
    private String organizationName;
    private String accountType;

    public JoinOrganizationResponse() {
    }

    public JoinOrganizationResponse(
            String message,
            String fullName,
            String email,
            String organizationName,
            String accountType) {

        this.message = message;
        this.fullName = fullName;
        this.email = email;
        this.organizationName = organizationName;
        this.accountType = accountType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }
}
