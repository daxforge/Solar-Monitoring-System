package com.solar.service;

import com.solar.dao.DeviceDao;
import com.solar.dao.RecommendationDao;
import com.solar.enums.DeviceStatus;
import com.solar.enums.DeviceType;
import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.enums.TariffCategory;
import com.solar.model.EnergyDevice;
import com.solar.model.Recommendation;
import com.solar.model.SolarPanel;
import com.solar.model.TariffPeriod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying explainable Smart Energy Planner recommendation rules.
 */
class PlannerServiceTest {

    private RecommendationDao mockRecommendationDao;
    private DeviceDao mockDeviceDao;
    private com.solar.dao.TariffDao mockTariffDao;
    private TariffService tariffService;
    private PlannerService plannerService;

    @BeforeEach
    void setUp() {
        mockRecommendationDao = mock(RecommendationDao.class);
        mockDeviceDao = mock(DeviceDao.class);
        mockTariffDao = mock(com.solar.dao.TariffDao.class);
        tariffService = new TariffService(mockTariffDao);
        plannerService = new PlannerService(mockRecommendationDao, mockDeviceDao, tariffService);
    }

    @Test
    @DisplayName("Should generate SOLAR_SURPLUS recommendation when solar harvest exceeds load and battery is not full")
    void testSolarSurplusRule() {
        Long userId = 2L;
        Double prodKw = 5.5;
        Double consKw = 1.8;
        Double battPct = 65.0;
        LocalTime midday = LocalTime.of(12, 30);

        TariffPeriod standardTariff = new TariffPeriod(1L, "Standard Day", TariffCategory.STANDARD,
                LocalTime.of(6, 0), LocalTime.of(17, 0), 0.18, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(standardTariff));
        when(mockDeviceDao.findByOwnerId(userId)).thenReturn(Collections.emptyList());
        when(mockRecommendationDao.findOpenByRule(eq(userId), eq("SOLAR_SURPLUS"))).thenReturn(Optional.empty());

        List<Recommendation> result = plannerService.evaluateRules(userId, prodKw, consKw, battPct, midday);

        assertFalse(result.isEmpty());
        Recommendation rec = result.stream().filter(r -> "SOLAR_SURPLUS".equals(r.getRuleKey())).findFirst().orElse(null);
        assertNotNull(rec);
        assertEquals(RecommendationPriority.MEDIUM, rec.getPriority());
        assertTrue(rec.getTitle().contains("Solar production is high"));
        assertTrue(rec.getEstimatedSaving() > 0.0);
        verify(mockRecommendationDao, times(1)).create(any(Recommendation.class));
    }

    @Test
    @DisplayName("Should generate PEAK_TARIFF_APPROACH recommendation when peak tariff is active and household load is high")
    void testPeakTariffApproachRule() {
        Long userId = 2L;
        Double prodKw = 1.0;
        Double consKw = 3.8; // High load
        Double battPct = 50.0;
        LocalTime evening = LocalTime.of(18, 0);

        TariffPeriod peakTariff = new TariffPeriod(3L, "Peak Evening", TariffCategory.PEAK,
                LocalTime.of(17, 0), LocalTime.of(21, 0), 0.38, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(peakTariff));
        when(mockDeviceDao.findByOwnerId(userId)).thenReturn(Collections.emptyList());
        when(mockRecommendationDao.findOpenByRule(eq(userId), eq("PEAK_TARIFF_APPROACH"))).thenReturn(Optional.empty());

        List<Recommendation> result = plannerService.evaluateRules(userId, prodKw, consKw, battPct, evening);

        Recommendation rec = result.stream().filter(r -> "PEAK_TARIFF_APPROACH".equals(r.getRuleKey())).findFirst().orElse(null);
        assertNotNull(rec);
        assertEquals(RecommendationPriority.HIGH, rec.getPriority());
        assertTrue(rec.getTitle().contains("Peak tariff starts soon; reduce non-essential load"));
    }

    @Test
    @DisplayName("Should generate LOW_BATTERY_RESERVE recommendation when battery drops below 20%")
    void testLowBatteryReserveRule() {
        Long userId = 2L;
        Double prodKw = 0.5;
        Double consKw = 2.0;
        Double battPct = 14.5; // Below 20%
        LocalTime night = LocalTime.of(21, 30);

        TariffPeriod standard = new TariffPeriod(1L, "Standard", TariffCategory.STANDARD,
                LocalTime.of(6, 0), LocalTime.of(22, 0), 0.18, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(standard));
        when(mockDeviceDao.findByOwnerId(userId)).thenReturn(Collections.emptyList());
        when(mockRecommendationDao.findOpenByRule(eq(userId), eq("LOW_BATTERY_RESERVE"))).thenReturn(Optional.empty());

        List<Recommendation> result = plannerService.evaluateRules(userId, prodKw, consKw, battPct, night);

        Recommendation rec = result.stream().filter(r -> "LOW_BATTERY_RESERVE".equals(r.getRuleKey())).findFirst().orElse(null);
        assertNotNull(rec);
        assertEquals(RecommendationPriority.HIGH, rec.getPriority());
        assertTrue(rec.getTitle().contains("Battery reserve is below 20%"));
    }

    @Test
    @DisplayName("Should generate HARDWARE_ANOMALY recommendation when an owned device is offline")
    void testHardwareAnomalyRule() {
        Long userId = 4L;
        LocalTime time = LocalTime.of(14, 0);

        EnergyDevice offlinePanel = new SolarPanel(10L, "DEV-SP-004", "Auxiliary SunTracker",
                "East Lawn", DeviceStatus.OFFLINE, 3.5, userId, LocalDate.now());
        when(mockDeviceDao.findByOwnerId(userId)).thenReturn(List.of(offlinePanel));

        TariffPeriod standard = new TariffPeriod(1L, "Standard", TariffCategory.STANDARD,
                LocalTime.of(6, 0), LocalTime.of(17, 0), 0.18, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(standard));
        when(mockRecommendationDao.findOpenByRule(eq(userId), eq("HARDWARE_ANOMALY_DEV-SP-004"))).thenReturn(Optional.empty());

        List<Recommendation> result = plannerService.evaluateRules(userId, 0.0, 1.5, 70.0, time);

        Recommendation rec = result.stream().filter(r -> r.getRuleKey().equals("HARDWARE_ANOMALY_DEV-SP-004")).findFirst().orElse(null);
        assertNotNull(rec);
        assertEquals(RecommendationPriority.HIGH, rec.getPriority());
        assertTrue(rec.getTitle().contains("DEV-SP-004 is offline; schedule maintenance"));
    }

    @Test
    @DisplayName("Should successfully dismiss active recommendation")
    void testDismissRecommendation() {
        Long recId = 42L;
        when(mockRecommendationDao.updateStatus(recId, RecommendationStatus.DISMISSED)).thenReturn(true);

        boolean dismissed = plannerService.dismiss(recId);
        assertTrue(dismissed);
        verify(mockRecommendationDao).updateStatus(recId, RecommendationStatus.DISMISSED);
    }
}
