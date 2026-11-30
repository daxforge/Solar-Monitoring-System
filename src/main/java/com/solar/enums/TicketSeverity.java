package com.solar.enums;

/**
 * Severity grading for hardware maintenance tickets.
 */
public enum TicketSeverity {
    LOW("Low", "badge-info"),
    MEDIUM("Medium", "badge-warning"),
    HIGH("High", "badge-warning"),
    CRITICAL("Critical", "badge-critical");

    private final String label;
    private final String badgeClass;

    TicketSeverity(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public static TicketSeverity fromString(String val) {
        if (val == null || val.trim().isEmpty()) return MEDIUM;
        try {
            return TicketSeverity.valueOf(val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return MEDIUM;
        }
    }
}
