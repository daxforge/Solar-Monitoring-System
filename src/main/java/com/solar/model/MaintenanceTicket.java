package com.solar.model;

import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;

import java.time.LocalDateTime;

/**
 * Domain entity for tracking hardware repairs, maintenance cycles, and service timelines.
 */
public class MaintenanceTicket {
    private Long id;
    private String ticketCode;
    private Long deviceId;
    private String deviceCode;
    private String deviceName;
    private String title;
    private String description;
    private TicketSeverity severity;
    private TicketStatus status;
    private String assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    public MaintenanceTicket() {
        this.status = TicketStatus.OPEN;
        this.severity = TicketSeverity.MEDIUM;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public MaintenanceTicket(Long id, String ticketCode, Long deviceId,
                             String deviceCode, String deviceName,
                             String title, String description,
                             TicketSeverity severity, TicketStatus status,
                             String assignedTo, LocalDateTime createdAt,
                             LocalDateTime updatedAt, LocalDateTime resolvedAt) {
        this.id = id;
        this.ticketCode = ticketCode;
        this.deviceId = deviceId;
        this.deviceCode = deviceCode;
        this.deviceName = deviceName;
        this.title = title;
        this.description = description;
        this.severity = severity != null ? severity : TicketSeverity.MEDIUM;
        this.status = status != null ? status : TicketStatus.OPEN;
        this.assignedTo = assignedTo;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.updatedAt = updatedAt != null ? updatedAt : LocalDateTime.now();
        this.resolvedAt = resolvedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketCode() {
        return ticketCode;
    }

    public void setTicketCode(String ticketCode) {
        this.ticketCode = ticketCode;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceCode() {
        return deviceCode;
    }

    public void setDeviceCode(String deviceCode) {
        this.deviceCode = deviceCode;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TicketSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(TicketSeverity severity) {
        this.severity = severity;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
}
