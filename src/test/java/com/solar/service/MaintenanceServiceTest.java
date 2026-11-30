package com.solar.service;

import com.solar.dao.AlertDao;
import com.solar.dao.DeviceDao;
import com.solar.dao.EnergyReadingDao;
import com.solar.dao.MaintenanceTicketDao;
import com.solar.enums.AlertSeverity;
import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.exception.ValidationException;
import com.solar.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying device health scoring and maintenance ticket workflows.
 */
class MaintenanceServiceTest {

    private MaintenanceTicketDao mockTicketDao;
    private DeviceDao mockDeviceDao;
    private AlertDao mockAlertDao;
    private EnergyReadingDao mockReadingDao;
    private MaintenanceService maintenanceService;

    @BeforeEach
    void setUp() {
        mockTicketDao = mock(MaintenanceTicketDao.class);
        mockDeviceDao = mock(DeviceDao.class);
        mockAlertDao = mock(AlertDao.class);
        mockReadingDao = mock(EnergyReadingDao.class);
        maintenanceService = new MaintenanceService(mockTicketDao, mockDeviceDao, mockAlertDao, mockReadingDao);
    }

    @Test
    @DisplayName("Online device with zero unread alerts and fresh telemetry receives Optimal score >= 90")
    void testOptimalDeviceHealthScore() {
        EnergyDevice device = new SolarPanel(1L, "DEV-SP-001", "Rooftop Solar Array",
                "Roof", DeviceStatus.ONLINE, 6.5, 2L, LocalDate.now());

        when(mockAlertDao.findByDeviceId(1L)).thenReturn(Collections.emptyList());
        EnergyReading freshReading = new EnergyReading(100L, 1L, LocalDateTime.now().minusMinutes(3), 5.2, 1.1, 80.0);
        when(mockReadingDao.findLatestByDeviceId(1L)).thenReturn(Optional.of(freshReading));

        DeviceHealthScore score = maintenanceService.calculateHealthScore(device);

        assertNotNull(score);
        assertTrue(score.getOverallScore() >= 90, "Score should be optimal (>=90)");
        assertEquals("Optimal", score.getRatingLabel());
        assertEquals(40, score.getStatusScore());
        assertEquals(30, score.getAlertScore());
        assertEquals(20, score.getTelemetryScore());
    }

    @Test
    @DisplayName("Offline device with critical alerts incurs significant score degradation")
    void testOfflineCriticalDeviceHealthScore() {
        EnergyDevice device = new SolarPanel(10L, "DEV-SP-004", "Auxiliary SunTracker",
                "Lawn", DeviceStatus.OFFLINE, 3.5, 4L, LocalDate.now());

        Alert criticalAlert = new Alert(50L, 4L, 10L, AlertSeverity.CRITICAL, "Sensor Timeout", false, LocalDateTime.now().minusHours(4));
        when(mockAlertDao.findByDeviceId(10L)).thenReturn(List.of(criticalAlert));
        // Stale reading > 5 hours ago
        EnergyReading staleReading = new EnergyReading(90L, 10L, LocalDateTime.now().minusHours(5), 0.0, 0.0, 0.0);
        when(mockReadingDao.findLatestByDeviceId(10L)).thenReturn(Optional.of(staleReading));

        DeviceHealthScore score = maintenanceService.calculateHealthScore(device);

        assertNotNull(score);
        assertTrue(score.getOverallScore() < 50, "Score should be degraded (<50)");
        assertEquals("Critical", score.getRatingLabel());
        assertEquals(0, score.getStatusScore()); // 0 pts for offline
    }

    @Test
    @DisplayName("Creating ticket with missing title or invalid device throws ValidationException")
    void testTicketValidation() {
        assertThrows(ValidationException.class, () ->
                maintenanceService.createTicket("TCK-001", null, "Title", "Desc", TicketSeverity.HIGH, "Marcus"));

        when(mockDeviceDao.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ValidationException.class, () ->
                maintenanceService.createTicket("TCK-001", 999L, "Title", "Desc", TicketSeverity.HIGH, "Marcus"));
    }
}
