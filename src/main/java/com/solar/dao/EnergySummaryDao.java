package com.solar.dao;

import com.solar.model.EnergySummary;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object for historical and aggregated energy sustainability figures.
 */
public interface EnergySummaryDao {
    List<EnergySummary> findByUserIdAndRange(Long userId, LocalDate fromDate, LocalDate toDate);
    Optional<EnergySummary> findByUserIdAndDate(Long userId, LocalDate date);
    boolean upsert(EnergySummary summary);
    Map<String, Object> getAggregatedKPIs(Long userId, int days);
}
