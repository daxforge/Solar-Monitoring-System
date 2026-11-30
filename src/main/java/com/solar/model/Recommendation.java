package com.solar.model;

import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;

import java.time.LocalDateTime;

/**
 * Domain entity representing an explainable, actionable energy efficiency recommendation.
 */
public class Recommendation {
    private Long id;
    private Long userId;
    private String ruleKey;
    private String title;
    private String reason;
    private RecommendationPriority priority;
    private Double estimatedSaving;
    private RecommendationStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime dismissedAt;

    public Recommendation() {
        this.status = RecommendationStatus.NEW;
        this.priority = RecommendationPriority.MEDIUM;
        this.estimatedSaving = 0.0;
        this.createdAt = LocalDateTime.now();
    }

    public Recommendation(Long id, Long userId, String ruleKey, String title,
                          String reason, RecommendationPriority priority,
                          Double estimatedSaving, RecommendationStatus status,
                          LocalDateTime createdAt, LocalDateTime dismissedAt) {
        this.id = id;
        this.userId = userId;
        this.ruleKey = ruleKey;
        this.title = title;
        this.reason = reason;
        this.priority = priority != null ? priority : RecommendationPriority.MEDIUM;
        this.estimatedSaving = estimatedSaving != null ? estimatedSaving : 0.0;
        this.status = status != null ? status : RecommendationStatus.NEW;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.dismissedAt = dismissedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRuleKey() {
        return ruleKey;
    }

    public void setRuleKey(String ruleKey) {
        this.ruleKey = ruleKey;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public RecommendationPriority getPriority() {
        return priority;
    }

    public void setPriority(RecommendationPriority priority) {
        this.priority = priority;
    }

    public Double getEstimatedSaving() {
        return estimatedSaving;
    }

    public void setEstimatedSaving(Double estimatedSaving) {
        this.estimatedSaving = estimatedSaving;
    }

    public RecommendationStatus getStatus() {
        return status;
    }

    public void setStatus(RecommendationStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getDismissedAt() {
        return dismissedAt;
    }

    public void setDismissedAt(LocalDateTime dismissedAt) {
        this.dismissedAt = dismissedAt;
    }
}
