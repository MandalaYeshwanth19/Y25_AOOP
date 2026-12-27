
package com.example.backend.dto.respondent;
import com.example.backend.dto.dashboard.RecentSubmissionResponse;

import java.util.List;

public class RespondentDashboardResponse {

    private String name;
    private String initials;
    private List<AvailableFeedbackFormResponse> availableForms;
    private List<RecentSubmissionResponse> recentSubmissions;

    public RespondentDashboardResponse() {
    }

    public RespondentDashboardResponse(
            String name,
            String initials,
            List<AvailableFeedbackFormResponse> availableForms,
            List<RecentSubmissionResponse> recentSubmissions
    ) {
        this.name = name;
        this.initials = initials;
        this.availableForms = availableForms;
        this.recentSubmissions = recentSubmissions;
    }

    public String getName() {
        return name;
    }

    public String getInitials() {
        return initials;
    }

    public List<AvailableFeedbackFormResponse> getAvailableForms() {
        return availableForms;
    }

    public List<RecentSubmissionResponse> getRecentSubmissions() {
        return recentSubmissions;
    }
}
