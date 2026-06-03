package com.mycompany.crsproject.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class RecoveryRecommendation implements Serializable {

    private static final long serialVersionUID = 1L;

    private String recommendationId;
    private String text;
    private String byRoleCode;
    private LocalDateTime createdAt;

    public RecoveryRecommendation() {
        // default constructor kept for serialization
    }

    public RecoveryRecommendation(String recommendationId, String text, String byRoleCode, LocalDateTime createdAt) {
        // store a single recommendation entry
        this.recommendationId = recommendationId;
        this.text = text;
        this.byRoleCode = byRoleCode;
        this.createdAt = createdAt;
    }

    public String getRecommendationId() { return recommendationId; }
    public void setRecommendationId(String recommendationId) { this.recommendationId = recommendationId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getByRoleCode() { return byRoleCode; }
    public void setByRoleCode(String byRoleCode) { this.byRoleCode = byRoleCode; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
