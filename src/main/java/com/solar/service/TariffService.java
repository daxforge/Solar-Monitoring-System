package com.solar.service;

import com.solar.dao.TariffDao;
import com.solar.dao.impl.TariffDaoImpl;
import com.solar.enums.TariffCategory;
import com.solar.exception.ValidationException;
import com.solar.model.TariffPeriod;
import com.solar.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Service managing Time-of-Use (TOU) electricity tariffs and active rate lookups.
 */
public class TariffService {
    private static final Logger logger = LoggerFactory.getLogger(TariffService.class);
    private final TariffDao tariffDao;

    public TariffService() {
        this.tariffDao = new TariffDaoImpl();
    }

    public TariffService(TariffDao tariffDao) {
        this.tariffDao = tariffDao;
    }

    public List<TariffPeriod> getAllTariffs() {
        return tariffDao.findAll();
    }

    public List<TariffPeriod> getActiveTariffs() {
        return tariffDao.findActive();
    }

    public Optional<TariffPeriod> getTariffById(Long id) {
        return tariffDao.findById(id);
    }

    /**
     * Determines which active tariff applies to the specified time of day.
     * Falls back to a default standard rate ($0.18/kWh) if no active schedule matches.
     */
    public TariffPeriod getCurrentActiveTariff(LocalTime time) {
        if (time == null) time = LocalTime.now();
        List<TariffPeriod> activeList = tariffDao.findActive();
        for (TariffPeriod tp : activeList) {
            if (tp.appliesTo(time)) {
                return tp;
            }
        }
        // Fallback default
        return new TariffPeriod(0L, "Default Standard Rate", TariffCategory.STANDARD,
                LocalTime.MIN, LocalTime.MAX, 0.1800, true, LocalDateTime.now());
    }

    public TariffPeriod getCurrentActiveTariff() {
        return getCurrentActiveTariff(LocalTime.now());
    }

    /**
     * Finds the next active tariff starting within a window of minutes (e.g. 60-120 minutes).
     */
    public Optional<TariffPeriod> getUpcomingTariff(LocalTime time, int withinMinutes) {
        if (time == null) time = LocalTime.now();
        List<TariffPeriod> activeList = tariffDao.findActive();
        LocalTime windowEnd = time.plusMinutes(withinMinutes);

        for (TariffPeriod tp : activeList) {
            LocalTime start = tp.getStartTime();
            if (start != null && !tp.appliesTo(time)) {
                if (start.isAfter(time) && (start.isBefore(windowEnd) || start.equals(windowEnd))) {
                    return Optional.of(tp);
                }
            }
        }
        return Optional.empty();
    }

    public TariffPeriod createTariff(String name, TariffCategory category,
                                     LocalTime startTime, LocalTime endTime,
                                     Double ratePerKwh, boolean active) {
        ValidationUtil.requireNonBlank(name, "Tariff Name");
        ValidationUtil.validateTariffRate(ratePerKwh);
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start time and end time are required.");
        }
        if (category == null) category = TariffCategory.STANDARD;

        TariffPeriod tp = new TariffPeriod(null, name.trim(), category, startTime, endTime, ratePerKwh, active, LocalDateTime.now());
        tariffDao.create(tp);
        logger.info("Created new tariff period: {} ({}) at ${}/kWh", tp.getName(), tp.getCategory(), tp.getRatePerKwh());
        return tp;
    }

    public void updateTariff(Long id, String name, TariffCategory category,
                             LocalTime startTime, LocalTime endTime,
                             Double ratePerKwh, boolean active) {
        ValidationUtil.requireNonBlank(name, "Tariff Name");
        ValidationUtil.validateTariffRate(ratePerKwh);
        if (startTime == null || endTime == null) {
            throw new ValidationException("Start time and end time are required.");
        }

        TariffPeriod existing = tariffDao.findById(id)
                .orElseThrow(() -> new ValidationException("Tariff period with ID " + id + " does not exist."));

        existing.setName(name.trim());
        existing.setCategory(category != null ? category : TariffCategory.STANDARD);
        existing.setStartTime(startTime);
        existing.setEndTime(endTime);
        existing.setRatePerKwh(ratePerKwh);
        existing.setActive(active);

        tariffDao.update(existing);
        logger.info("Updated tariff period ID {}", id);
    }

    public void toggleActive(Long id, boolean active) {
        tariffDao.toggleActive(id, active);
    }

    public void deleteTariff(Long id) {
        tariffDao.delete(id);
    }
}
