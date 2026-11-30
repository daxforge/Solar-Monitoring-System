package com.solar.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Domain entity holding daily/monthly aggregated energy performance and sustainability figures.
 */
public class EnergySummary {
    private Long id;
    private Long userId;
    private LocalDate summaryDate;
    private Double solarGeneratedKwh;
    private Double gridConsumedKwh;
    private Double estimatedCost;
    private Double estimatedSavings;
    private Double selfConsumptionPct;
    private Double co2AvoidedKg;
    private LocalDateTime createdAt;

    public EnergySummary() {
        this.solarGeneratedKwh = 0.0;
        this.gridConsumedKwh = 0.0;
        this.estimatedCost = 0.0;
        this.estimatedSavings = 0.0;
        this.selfConsumptionPct = 0.0;
        this.co2AvoidedKg = 0.0;
    }

    public EnergySummary(Long id, Long userId, LocalDate summaryDate,
                         Double solarGeneratedKwh, Double gridConsumedKwh,
                         Double estimatedCost, Double estimatedSavings,
                         Double selfConsumptionPct, Double co2AvoidedKg,
                         LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.summaryDate = summaryDate;
        this.solarGeneratedKwh = solarGeneratedKwh;
        this.gridConsumedKwh = gridConsumedKwh;
        this.estimatedCost = estimatedCost;
        this.estimatedSavings = estimatedSavings;
        this.selfConsumptionPct = selfConsumptionPct;
        this.co2AvoidedKg = co2AvoidedKg;
        this.createdAt = createdAt;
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

    public LocalDate getSummaryDate() {
        return summaryDate;
    }

    public void setSummaryDate(LocalDate summaryDate) {
        this.summaryDate = summaryDate;
    }

    public Double getSolarGeneratedKwh() {
        return solarGeneratedKwh;
    }

    public void setSolarGeneratedKwh(Double solarGeneratedKwh) {
        this.solarGeneratedKwh = solarGeneratedKwh;
    }

    public Double getGridConsumedKwh() {
        return gridConsumedKwh;
    }

    public void setGridConsumedKwh(Double gridConsumedKwh) {
        this.gridConsumedKwh = gridConsumedKwh;
    }

    public Double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(Double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public Double getEstimatedSavings() {
        return estimatedSavings;
    }

    public void setEstimatedSavings(Double estimatedSavings) {
        this.estimatedSavings = estimatedSavings;
    }

    public Double getSelfConsumptionPct() {
        return selfConsumptionPct;
    }

    public void setSelfConsumptionPct(Double selfConsumptionPct) {
        this.selfConsumptionPct = selfConsumptionPct;
    }

    public Double getCo2AvoidedKg() {
        return co2AvoidedKg;
    }

    public void setCo2AvoidedKg(Double co2AvoidedKg) {
        this.co2AvoidedKg = co2AvoidedKg;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
