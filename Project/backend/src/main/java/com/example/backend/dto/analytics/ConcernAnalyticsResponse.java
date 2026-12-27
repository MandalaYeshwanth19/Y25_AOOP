
package com.example.backend.dto.analytics;

public class ConcernAnalyticsResponse {

    private Long id;
    private String name;
    private Integer count;
    private String severity;

    public ConcernAnalyticsResponse() {
    }

    public ConcernAnalyticsResponse(
            Long id,
            String name,
            Integer count,
            String severity
    ) {
        this.id = id;
        this.name = name;
        this.count = count;
        this.severity = severity;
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

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
