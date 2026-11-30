package com.solar.enums;

/**
 * Resolution workflow statuses for maintenance tickets.
 */
public enum TicketStatus {
    OPEN("Open", "chip-status-open"),
    IN_PROGRESS("In Progress", "chip-status-progress"),
    RESOLVED("Resolved", "chip-status-resolved"),
    CLOSED("Closed", "chip-status-closed");

    private final String label;
    private final String cssClass;

    TicketStatus(String label, String cssClass) {
        this.label = label;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getCssClass() {
        return cssClass;
    }

    public static TicketStatus fromString(String val) {
        if (val == null || val.trim().isEmpty()) return OPEN;
        try {
            return TicketStatus.valueOf(val.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return OPEN;
        }
    }
}
