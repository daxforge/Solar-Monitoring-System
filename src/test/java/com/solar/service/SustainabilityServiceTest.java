package com.solar.service;

import com.solar.dao.EnergyReadingDao;
import com.solar.dao.EnergySummaryDao;
import com.solar.enums.TariffCategory;
import com.solar.model.EnergySummary;
import com.solar.model.TariffPeriod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying financial savings, self-consumption percentage and CO2 calculations.
 */
class SustainabilityServiceTest {

    private EnergySummaryDao mockSummaryDao;
    private EnergyReadingDao mockReadingDao;
    private com.solar.dao.TariffDao mockTariffDao;
    private TariffService tariffService;
    private SustainabilityService sustainabilityService;

    @BeforeEach
    void setUp() {
        mockSummaryDao = mock(EnergySummaryDao.class);
        mockReadingDao = mock(EnergyReadingDao.class);
        mockTariffDao = mock(com.solar.dao.TariffDao.class);
        tariffService = new TariffService(mockTariffDao);
        sustainabilityService = new SustainabilityService(mockSummaryDao, mockReadingDao, tariffService);
    }

    @Test
    @DisplayName("Should correctly calculate CO2 avoided and financial savings")
    void testScorecardMetrics() {
        Long userId = 2L;
        Map<String, Object> kpis = new HashMap<>();
        kpis.put("totalSolarKwh", 200.0);
        kpis.put("totalGridKwh", 40.0);
        kpis.put("totalCost", 8.50);
        kpis.put("totalSavings", 36.00);
        kpis.put("avgSelfConsumption", 80.0);
        kpis.put("totalCo2Kg", 150.0);

        when(mockSummaryDao.getAggregatedKPIs(userId, 7)).thenReturn(kpis);

        Map<String, Object> scorecard = sustainabilityService.getSustainabilityScorecard(userId, 7);

        assertEquals(200.0, scorecard.get("totalSolarKwh"));
        assertEquals(36.00, scorecard.get("totalSavings"));
        assertTrue((double) scorecard.get("treesEquivalent") > 0.0);
        assertTrue((double) scorecard.get("savingsPercent") > 70.0);
    }

    @Test
    @DisplayName("Sync today summary correctly computes solar savings and CO2 from telemetry")
    void testSyncTodaySummary() {
        Long userId = 2L;
        TariffPeriod activeTariff = new TariffPeriod(1L, "Standard", TariffCategory.STANDARD,
                LocalTime.MIN, LocalTime.MAX, 0.20, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(activeTariff));

        Map<String, Object> point1 = new HashMap<>();
        point1.put("productionKw", 4.0);
        point1.put("consumptionKw", 1.5);

        Map<String, Object> point2 = new HashMap<>();
        point2.put("productionKw", 5.0);
        point2.put("consumptionKw", 2.0);

        when(mockReadingDao.getAggregatedByHour(eq(userId), isNull(), any(), any()))
                .thenReturn(List.of(point1, point2));

        EnergySummary summary = sustainabilityService.syncTodaySummary(userId);

        assertNotNull(summary);
        assertEquals(LocalDate.now(), summary.getSummaryDate());
        assertEquals(9.0, summary.getSolarGeneratedKwh());
        // CO2 avoided for 9 kWh = 9 * 0.75 = 6.75 kg
        assertEquals(6.75, summary.getCo2AvoidedKg());
        verify(mockSummaryDao).upsert(any(EnergySummary.class));
    }
}
