
package com.example.backend.dto.analytics;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class GenerateAnalysisRequest {

    @NotBlank(message = "Date range is required")
    @Pattern(
            regexp = "30d|90d|all",
            message = "Date range must be 30d, 90d, or all"
    )
    private String dateRange;

    private String categoryId = "all";

    public GenerateAnalysisRequest() {
    }

    public String getDateRange() {
        return dateRange;
    }

    public void setDateRange(String dateRange) {
        this.dateRange = dateRange;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }
}
