package com.solar.service;

import com.solar.dao.TariffDao;
import com.solar.enums.TariffCategory;
import com.solar.exception.ValidationException;
import com.solar.model.TariffPeriod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests verifying Time-of-Use tariff boundaries and active schedule lookups.
 */
class TariffServiceTest {

    private TariffDao mockTariffDao;
    private TariffService tariffService;

    @BeforeEach
    void setUp() {
        mockTariffDao = mock(TariffDao.class);
        tariffService = new TariffService(mockTariffDao);
    }

    @Test
    @DisplayName("Standard daytime tariff matches within [06:00, 16:00)")
    void testStandardDaytimeTariffMatching() {
        TariffPeriod standard = new TariffPeriod(2L, "Daytime Solar", TariffCategory.STANDARD,
                LocalTime.of(6, 0), LocalTime.of(16, 0), 0.165, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(standard));

        TariffPeriod match1 = tariffService.getCurrentActiveTariff(LocalTime.of(6, 0));
        assertEquals(2L, match1.getId());

        TariffPeriod match2 = tariffService.getCurrentActiveTariff(LocalTime.of(12, 30));
        assertEquals(2L, match2.getId());

        // At 16:00 it should not match standard
        TariffPeriod outside = tariffService.getCurrentActiveTariff(LocalTime.of(16, 0));
        assertNotEquals(2L, outside.getId());
    }

    @Test
    @DisplayName("Overnight tariff spanning midnight correctly applies across day boundary")
    void testOvernightTariffMatching() {
        TariffPeriod overnight = new TariffPeriod(1L, "Super Off-Peak Night", TariffCategory.OFF_PEAK,
                LocalTime.of(22, 0), LocalTime.of(6, 0), 0.085, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(overnight));

        // 23:15 is inside overnight interval
        TariffPeriod lateNight = tariffService.getCurrentActiveTariff(LocalTime.of(23, 15));
        assertEquals(1L, lateNight.getId());

        // 03:30 is inside overnight interval (past midnight)
        TariffPeriod earlyMorning = tariffService.getCurrentActiveTariff(LocalTime.of(3, 30));
        assertEquals(1L, earlyMorning.getId());

        // 10:00 is outside
        TariffPeriod daytime = tariffService.getCurrentActiveTariff(LocalTime.of(10, 0));
        assertNotEquals(1L, daytime.getId());
    }

    @Test
    @DisplayName("Should detect upcoming peak tariff within 90 minutes")
    void testUpcomingTariffDetection() {
        TariffPeriod peak = new TariffPeriod(3L, "Peak Evening", TariffCategory.PEAK,
                LocalTime.of(17, 0), LocalTime.of(21, 0), 0.385, true, LocalDateTime.now());
        when(mockTariffDao.findActive()).thenReturn(List.of(peak));

        // At 16:00, peak starts in 60 minutes
        Optional<TariffPeriod> upcoming = tariffService.getUpcomingTariff(LocalTime.of(16, 0), 90);
        assertTrue(upcoming.isPresent());
        assertEquals(3L, upcoming.get().getId());

        // At 14:00, peak is 180 minutes away (outside 90m window)
        Optional<TariffPeriod> notUpcoming = tariffService.getUpcomingTariff(LocalTime.of(14, 0), 90);
        assertFalse(notUpcoming.isPresent());
    }

    @Test
    @DisplayName("Should reject invalid negative tariff rates")
    void testTariffValidation() {
        assertThrows(ValidationException.class, () ->
                tariffService.createTariff("Invalid", TariffCategory.STANDARD,
                        LocalTime.of(6, 0), LocalTime.of(12, 0), -0.05, true));
    }
}
