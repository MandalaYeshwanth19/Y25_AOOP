
package com.example.backend.dto.analytics;

public class TopicAnalyticsResponse {

    private Long id;
    private String name;
    private Integer mentions;

    public TopicAnalyticsResponse() {
    }

    public TopicAnalyticsResponse(Long id, String name, Integer mentions) {
        this.id = id;
        this.name = name;
        this.mentions = mentions;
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

    public Integer getMentions() {
        return mentions;
    }

    public void setMentions(Integer mentions) {
        this.mentions = mentions;
    }
}
