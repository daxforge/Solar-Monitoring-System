package com.solar.dao;

import com.solar.model.TariffPeriod;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for Time-of-Use (TOU) tariff pricing periods.
 */
public interface TariffDao {
    List<TariffPeriod> findAll();
    List<TariffPeriod> findActive();
    Optional<TariffPeriod> findById(Long id);
    boolean create(TariffPeriod tariff);
    boolean update(TariffPeriod tariff);
    boolean toggleActive(Long id, boolean active);
    boolean delete(Long id);
}
