
package com.example.backend.dto.analytics;

public class SuggestionAnalyticsResponse {

    private Long id;
    private String text;

    public SuggestionAnalyticsResponse() {
    }

    public SuggestionAnalyticsResponse(Long id, String text) {
        this.id = id;
        this.text = text;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
