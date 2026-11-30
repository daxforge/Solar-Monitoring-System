package com.solar.enums;

/**
 * Lifecycle states of homeowner recommendations.
 */
public enum RecommendationStatus {
    NEW("New", "chip-new"),
    VIEWED("Viewed", "chip-viewed"),
    DISMISSED("Dismissed", "chip-dismissed");

    private final String label;
    private final String cssClass;

    RecommendationStatus(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }

    public static RecommendationStatus fromString(String val) {
        if (val == null || val.trim().isEmpty()) return NEW;
        try {
            return RecommendationStatus.valueOf(val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return NEW;
        }
    }
}
