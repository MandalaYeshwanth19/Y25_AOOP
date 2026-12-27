
package com.example.backend.dto.auth;

public class AdminRegistrationResponse {

    private String message;

    private String organizationCode;

    public AdminRegistrationResponse() {
    }

    public AdminRegistrationResponse(String message, String organizationCode) {
        this.message = message;
        this.organizationCode = organizationCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
    }
}
