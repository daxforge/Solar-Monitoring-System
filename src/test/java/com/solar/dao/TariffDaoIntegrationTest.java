package com.solar.dao;

import com.solar.dao.impl.TariffDaoImpl;
import com.solar.enums.TariffCategory;
import com.solar.model.TariffPeriod;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests verifying PreparedStatement CRUD operations on tariff_periods table.
 */
class TariffDaoIntegrationTest {

    private TariffDao tariffDao;

    @BeforeEach
    void setUp() {
        tariffDao = new TariffDaoImpl();
    }

    @Test
    @DisplayName("Should retrieve seeded active tariff periods")
    void testFindAllAndFindActive() {
        List<TariffPeriod> all = tariffDao.findAll();
        assertNotNull(all);
        assertFalse(all.isEmpty(), "Seeded tariffs should be present in database");

        List<TariffPeriod> active = tariffDao.findActive();
        assertNotNull(active);
        assertTrue(active.stream().allMatch(TariffPeriod::isActive));
    }

    @Test
    @DisplayName("Should create, update, and toggle active state of a tariff period")
    void testTariffCrudLifecycle() {
        String testName = "Integration Test Surge " + System.currentTimeMillis();
        TariffPeriod tp = new TariffPeriod(null, testName, TariffCategory.PEAK,
                LocalTime.of(15, 0), LocalTime.of(18, 0), 0.4250, true, LocalDateTime.now());

        boolean created = tariffDao.create(tp);
        assertTrue(created);
        assertNotNull(tp.getId(), "Generated ID should be populated");

        // Read by ID
        Optional<TariffPeriod> retrieved = tariffDao.findById(tp.getId());
        assertTrue(retrieved.isPresent());
        assertEquals(testName, retrieved.get().getName());
        assertEquals(TariffCategory.PEAK, retrieved.get().getCategory());

        // Toggle Active
        boolean toggled = tariffDao.toggleActive(tp.getId(), false);
        assertTrue(toggled);
        Optional<TariffPeriod> toggledTp = tariffDao.findById(tp.getId());
        assertTrue(toggledTp.isPresent());
        assertFalse(toggledTp.get().isActive());

        // Delete cleanup
        boolean deleted = tariffDao.delete(tp.getId());
        assertTrue(deleted);
        assertFalse(tariffDao.findById(tp.getId()).isPresent());
    }
}
