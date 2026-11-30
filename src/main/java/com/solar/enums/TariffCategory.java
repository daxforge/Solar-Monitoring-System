package com.solar.enums;

/**
 * Categories for Time-of-Use (TOU) electricity pricing periods.
 */
public enum TariffCategory {
    OFF_PEAK("Off-Peak", "tariff-offpeak", "Super/standard off-peak hours with low demand rates"),
    STANDARD("Standard", "tariff-standard", "Normal daylight grid baseline rate"),
    PEAK("Peak Demand", "tariff-peak", "High evening demand surge tariff");

    private final String displayName;
    private final String cssClass;
    private final String description;

    TariffCategory(String displayName, String cssClass, String description) {
        this.displayName = displayName;
        this.cssClass = cssClass;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCssClass() {
        return cssClass;
    }

    public String getDescription() {
        return description;
    }

    public static TariffCategory fromString(String name) {
        if (name == null || name.trim().isEmpty()) {
            return STANDARD;
        }
        try {
            return TariffCategory.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return STANDARD;
        }
    }
}
