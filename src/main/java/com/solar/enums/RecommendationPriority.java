package com.solar.enums;

/**
 * Priority levels for Smart Energy Planner recommendations.
 */
public enum RecommendationPriority {
    HIGH("High", "badge-critical", "Immediate action recommended"),
    MEDIUM("Medium", "badge-warning", "Energy efficiency optimization"),
    LOW("Low", "badge-info", "Discretionary load shift");

    private final String displayName;
    private final String badgeClass;
    private final String description;

    RecommendationPriority(String displayName, String badgeClass, String description) {
        this.displayName = displayName;
        this.badgeClass = badgeClass;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public String getDescription() {
        return description;
    }

    public static RecommendationPriority fromString(String val) {
        if (val == null || val.trim().isEmpty()) return MEDIUM;
        try {
            return RecommendationPriority.valueOf(val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MEDIUM;
        }
    }
}
