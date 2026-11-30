package com.solar.service;

import com.solar.dao.AlertDao;
import com.solar.dao.DeviceDao;
import com.solar.dao.EnergyReadingDao;
import com.solar.dao.MaintenanceTicketDao;
import com.solar.dao.impl.AlertDaoImpl;
import com.solar.dao.impl.DeviceDaoImpl;
import com.solar.dao.impl.EnergyReadingDaoImpl;
import com.solar.dao.impl.MaintenanceTicketDaoImpl;
import com.solar.enums.AlertSeverity;
import com.solar.enums.DeviceStatus;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.exception.ValidationException;
import com.solar.model.*;
import com.solar.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Service orchestrating hardware health telemetry scoring, maintenance ticket lifecycle,
 * and service inspection timelines.
 */
public class MaintenanceService {
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceService.class);

    private final MaintenanceTicketDao ticketDao;
    private final DeviceDao deviceDao;
    private final AlertDao alertDao;
    private final EnergyReadingDao readingDao;

    public MaintenanceService() {
        this.ticketDao = new MaintenanceTicketDaoImpl();
        this.deviceDao = new DeviceDaoImpl();
        this.alertDao = new AlertDaoImpl();
        this.readingDao = new EnergyReadingDaoImpl();
    }

    public MaintenanceService(MaintenanceTicketDao ticketDao, DeviceDao deviceDao,
                              AlertDao alertDao, EnergyReadingDao readingDao) {
        this.ticketDao = ticketDao;
        this.deviceDao = deviceDao;
        this.alertDao = alertDao;
        this.readingDao = readingDao;
    }

    public List<MaintenanceTicket> getAllTickets() {
        return ticketDao.findAll();
    }

    public List<MaintenanceTicket> getTicketsByDevice(Long deviceId) {
        return ticketDao.findByDeviceId(deviceId);
    }

    public List<MaintenanceTicket> getTicketsByStatus(TicketStatus status) {
        return ticketDao.findByStatus(status);
    }

    public Optional<MaintenanceTicket> getTicketById(Long id) {
        return ticketDao.findById(id);
    }

    public int getOpenTicketCount() {
        return ticketDao.countOpenTickets();
    }

    /**
     * Creates a new maintenance ticket with server-side validation.
     */
    public MaintenanceTicket createTicket(String ticketCode, Long deviceId, String title,
                                         String description, TicketSeverity severity,
                                         String assignedTo) {
        ValidationUtil.validateTicketCode(ticketCode);
        ValidationUtil.requireNonBlank(title, "Ticket Title");
        ValidationUtil.requireNonBlank(description, "Description");
        ValidationUtil.requireNonBlank(assignedTo, "Assigned Person");

        if (deviceId == null || deviceId <= 0) {
            throw new ValidationException("A valid target hardware device must be selected.");
        }

        EnergyDevice device = deviceDao.findById(deviceId)
                .orElseThrow(() -> new ValidationException("Target hardware device not found (ID: " + deviceId + ")"));

        if (ticketDao.findByCode(ticketCode.trim().toUpperCase()).isPresent()) {
            throw new ValidationException("Ticket code '" + ticketCode + "' is already in use.");
        }

        MaintenanceTicket ticket = new MaintenanceTicket(
                null,
                ticketCode.trim().toUpperCase(),
                deviceId,
                device.getDeviceCode(),
                device.getName(),
                title.trim(),
                description.trim(),
                severity != null ? severity : TicketSeverity.MEDIUM,
                TicketStatus.OPEN,
                assignedTo.trim(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                null
        );

        ticketDao.create(ticket);
        logger.info("Maintenance ticket created: {} for device {}", ticket.getTicketCode(), device.getDeviceCode());
        return ticket;
    }

    /**
     * Updates an existing ticket's details, severity, status, or resolution.
     */
    public void updateTicket(Long id, String title, String description,
                             TicketSeverity severity, TicketStatus status, String assignedTo) {
        ValidationUtil.requireNonBlank(title, "Ticket Title");
        ValidationUtil.requireNonBlank(description, "Description");
        ValidationUtil.requireNonBlank(assignedTo, "Assigned Person");

        MaintenanceTicket existing = ticketDao.findById(id)
                .orElseThrow(() -> new ValidationException("Ticket not found with ID " + id));

        existing.setTitle(title.trim());
        existing.setDescription(description.trim());
        if (severity != null) existing.setSeverity(severity);
        if (status != null) existing.setStatus(status);
        existing.setAssignedTo(assignedTo.trim());

        if (status == TicketStatus.RESOLVED || status == TicketStatus.CLOSED) {
            if (existing.getResolvedAt() == null) {
                existing.setResolvedAt(LocalDateTime.now());
            }
        } else {
            existing.setResolvedAt(null);
        }

        ticketDao.update(existing);
        logger.info("Updated maintenance ticket ID {}", id);
    }

    public void updateStatus(Long id, TicketStatus status) {
        ticketDao.updateStatus(id, status);
    }

    /**
     * Dynamically calculates the 0-100% health score for a hardware device.
     */
    public DeviceHealthScore calculateHealthScore(EnergyDevice device) {
        DeviceHealthScore score = new DeviceHealthScore();
        score.setDeviceId(device.getId());
        score.setDeviceCode(device.getDeviceCode());
        score.setDeviceName(device.getName());
        score.setDeviceType(device.getType());
        score.setDeviceStatus(device.getStatus());

        // 1. Status factor (max 40 pts)
        int statusScore = 0;
        if (device.getStatus() == DeviceStatus.ONLINE) statusScore = 40;
        else if (device.getStatus() == DeviceStatus.MAINTENANCE) statusScore = 20;
        else statusScore = 0; // OFFLINE

        // 2. Alert factor (max 30 pts)
        List<Alert> deviceAlerts = alertDao.findByDeviceId(device.getId());
        int unreadAlerts = 0;
        int penalty = 0;
        for (Alert a : deviceAlerts) {
            if (!a.isRead()) {
                unreadAlerts++;
                if (a.getSeverity() == AlertSeverity.CRITICAL) penalty += 20;
                else if (a.getSeverity() == AlertSeverity.WARNING) penalty += 10;
                else penalty += 5;
            }
        }
        int alertScore = Math.max(0, 30 - penalty);
        score.setActiveAlertCount(unreadAlerts);

        // 3. Telemetry recency factor (max 20 pts)
        Optional<EnergyReading> latestReading = readingDao.findLatestByDeviceId(device.getId());
        int telemetryScore = 0;
        long minutesAgo = 9999;
        if (latestReading.isPresent()) {
            Duration diff = Duration.between(latestReading.get().getReadingTime(), LocalDateTime.now());
            minutesAgo = Math.max(0, diff.toMinutes());
            if (minutesAgo <= 15) telemetryScore = 20;
            else if (minutesAgo <= 120) telemetryScore = 12;
            else if (minutesAgo <= 720) telemetryScore = 6;
            else telemetryScore = 0;
        } else {
            telemetryScore = 5;
        }
        score.setLastSeenMinutesAgo(minutesAgo);

        // 4. Performance factor (max 10 pts)
        int perfScore = 10;
        if (device.getStatus() == DeviceStatus.OFFLINE) {
            perfScore = 0;
        } else if (device.getStatus() == DeviceStatus.MAINTENANCE) {
            perfScore = 5;
        }

        int total = statusScore + alertScore + telemetryScore + perfScore;
        total = Math.max(0, Math.min(100, total));

        score.setStatusScore(statusScore);
        score.setAlertScore(alertScore);
        score.setTelemetryScore(telemetryScore);
        score.setPerformanceScore(perfScore);
        score.setOverallScore(total);

        // Assign rating labels and color indicators
        if (total >= 88) {
            score.setRatingLabel("Optimal");
            score.setRatingColor("#10b981"); // emerald
        } else if (total >= 70) {
            score.setRatingLabel("Good");
            score.setRatingColor("#0284c7"); // sky
        } else if (total >= 50) {
            score.setRatingLabel("Degraded");
            score.setRatingColor("#f59e0b"); // amber
        } else {
            score.setRatingLabel("Critical");
            score.setRatingColor("#f43f5e"); // rose
        }

        return score;
    }

    /**
     * Builds an chronological timeline combining tickets and critical events for a device.
     */
    public List<Map<String, Object>> getMaintenanceTimeline(Long deviceId) {
        List<Map<String, Object>> timeline = new ArrayList<>();

        List<MaintenanceTicket> tickets = ticketDao.findByDeviceId(deviceId);
        for (MaintenanceTicket t : tickets) {
            Map<String, Object> event = new HashMap<>();
            event.put("type", "TICKET");
            event.put("date", t.getCreatedAt());
            event.put("title", "Ticket " + t.getTicketCode() + ": " + t.getTitle());
            event.put("description", t.getDescription());
            event.put("badge", t.getStatus().getLabel());
            event.put("badgeClass", t.getStatus().getCssClass());
            event.put("author", t.getAssignedTo());
            timeline.add(event);

            if (t.getResolvedAt() != null) {
                Map<String, Object> resEvent = new HashMap<>();
                resEvent.put("type", "RESOLUTION");
                resEvent.put("date", t.getResolvedAt());
                resEvent.put("title", "Ticket " + t.getTicketCode() + " Resolved");
                resEvent.put("description", "Service task completed and marked resolved by " + t.getAssignedTo());
                resEvent.put("badge", "RESOLVED");
                resEvent.put("badgeClass", "chip-status-resolved");
                resEvent.put("author", t.getAssignedTo());
                timeline.add(resEvent);
            }
        }

        List<Alert> alerts = alertDao.findByDeviceId(deviceId);
        for (Alert a : alerts) {
            if (a.getSeverity() == AlertSeverity.CRITICAL || a.getSeverity() == AlertSeverity.WARNING) {
                Map<String, Object> alertEvent = new HashMap<>();
                alertEvent.put("type", "ALERT");
                alertEvent.put("date", a.getCreatedAt());
                alertEvent.put("title", a.getSeverity().getLabel() + " Alert Triggered");
                alertEvent.put("description", a.getMessage());
                alertEvent.put("badge", a.getSeverity().getLabel());
                alertEvent.put("badgeClass", a.getSeverity().getBadgeClass());
                alertEvent.put("author", "Automated Sensor Engine");
                timeline.add(alertEvent);
            }
        }

        // Sort descending by event date
        timeline.sort((e1, e2) -> {
            LocalDateTime d1 = (LocalDateTime) e1.get("date");
            LocalDateTime d2 = (LocalDateTime) e2.get("date");
            if (d1 == null || d2 == null) return 0;
            return d2.compareTo(d1);
        });

        return timeline;
    }
}
