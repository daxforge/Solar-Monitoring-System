package com.solar.model;

import com.solar.enums.TariffCategory;

import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Domain entity representing an electricity pricing period with daily time bounds.
 */
public class TariffPeriod {
    private Long id;
    private String name;
    private TariffCategory category;
    private LocalTime startTime;
    private LocalTime endTime;
    private Double ratePerKwh;
    private boolean active;
    private LocalDateTime createdAt;

    public TariffPeriod() {
        this.active = true;
    }

    public TariffPeriod(Long id, String name, TariffCategory category,
                        LocalTime startTime, LocalTime endTime,
                        Double ratePerKwh, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.startTime = startTime;
        this.endTime = endTime;
        this.ratePerKwh = ratePerKwh;
        this.active = active;
        this.createdAt = createdAt;
    }

    /**
     * Determines whether a given time-of-day falls within this tariff schedule.
     * Accurately handles overnight intervals where startTime > endTime (e.g. 22:00 to 06:00).
     */
    public boolean appliesTo(LocalTime time) {
        if (!active || time == null || startTime == null || endTime == null) {
            return false;
        }
        if (startTime.isBefore(endTime)) {
            // Standard daytime or intra-day range: [start, end)
            return !time.isBefore(startTime) && time.isBefore(endTime);
        } else {
            // Overnight range spanning midnight: e.g. 22:00 to 06:00
            return !time.isBefore(startTime) || time.isBefore(endTime);
        }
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

    public TariffCategory getCategory() {
        return category;
    }

    public void setCategory(TariffCategory category) {
        this.category = category;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public Double getRatePerKwh() {
        return ratePerKwh;
    }

    public void setRatePerKwh(Double ratePerKwh) {
        this.ratePerKwh = ratePerKwh;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
