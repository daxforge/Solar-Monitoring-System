package com.solar.dao.impl;

import com.solar.dao.EnergySummaryDao;
import com.solar.exception.DataAccessException;
import com.solar.model.EnergySummary;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * JDBC implementation of EnergySummaryDao.
 */
public class EnergySummaryDaoImpl implements EnergySummaryDao {
    private static final Logger logger = LoggerFactory.getLogger(EnergySummaryDaoImpl.class);
    private final DBConnection dbConnection;

    public EnergySummaryDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public EnergySummaryDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<EnergySummary> findByUserIdAndRange(Long userId, LocalDate fromDate, LocalDate toDate) {
        List<EnergySummary> list = new ArrayList<>();
        String sql = "SELECT id, user_id, summary_date, solar_generated_kwh, grid_consumed_kwh, " +
                     "estimated_cost, estimated_savings, self_consumption_pct, co2_avoided_kg, created_at " +
                     "FROM energy_summaries WHERE user_id = ? AND summary_date BETWEEN ? AND ? " +
                     "ORDER BY summary_date ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDate(2, java.sql.Date.valueOf(fromDate));
            ps.setDate(3, java.sql.Date.valueOf(toDate));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving energy summaries for user {} in range {} to {}", userId, fromDate, toDate, e);
            throw new DataAccessException("Failed to query energy summaries", e);
        }
        return list;
    }

    @Override
    public Optional<EnergySummary> findByUserIdAndDate(Long userId, LocalDate date) {
        String sql = "SELECT id, user_id, summary_date, solar_generated_kwh, grid_consumed_kwh, " +
                     "estimated_cost, estimated_savings, self_consumption_pct, co2_avoided_kg, created_at " +
                     "FROM energy_summaries WHERE user_id = ? AND summary_date = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDate(2, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving energy summary for user {} on {}", userId, date, e);
            throw new DataAccessException("Failed to query energy summary by date", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean upsert(EnergySummary s) {
        // Query if exists
        Optional<EnergySummary> existing = findByUserIdAndDate(s.getUserId(), s.getSummaryDate());
        if (existing.isPresent()) {
            String sql = "UPDATE energy_summaries SET solar_generated_kwh = ?, grid_consumed_kwh = ?, " +
                         "estimated_cost = ?, estimated_savings = ?, self_consumption_pct = ?, co2_avoided_kg = ? " +
                         "WHERE id = ?";
            try (Connection conn = dbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, s.getSolarGeneratedKwh());
                ps.setDouble(2, s.getGridConsumedKwh());
                ps.setDouble(3, s.getEstimatedCost());
                ps.setDouble(4, s.getEstimatedSavings());
                ps.setDouble(5, s.getSelfConsumptionPct());
                ps.setDouble(6, s.getCo2AvoidedKg());
                ps.setLong(7, existing.get().getId());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                logger.error("Error updating energy summary for user {} on {}", s.getUserId(), s.getSummaryDate(), e);
                throw new DataAccessException("Failed to update energy summary", e);
            }
        } else {
            String sql = "INSERT INTO energy_summaries (user_id, summary_date, solar_generated_kwh, grid_consumed_kwh, " +
                         "estimated_cost, estimated_savings, self_consumption_pct, co2_avoided_kg, created_at) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (Connection conn = dbConnection.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, s.getUserId());
                ps.setDate(2, java.sql.Date.valueOf(s.getSummaryDate()));
                ps.setDouble(3, s.getSolarGeneratedKwh());
                ps.setDouble(4, s.getGridConsumedKwh());
                ps.setDouble(5, s.getEstimatedCost());
                ps.setDouble(6, s.getEstimatedSavings());
                ps.setDouble(7, s.getSelfConsumptionPct());
                ps.setDouble(8, s.getCo2AvoidedKg());
                ps.setTimestamp(9, Timestamp.valueOf(s.getCreatedAt() != null ? s.getCreatedAt() : LocalDateTime.now()));

                int affected = ps.executeUpdate();
                if (affected > 0) {
                    try (ResultSet gk = ps.getGeneratedKeys()) {
                        if (gk.next()) s.setId(gk.getLong(1));
                    }
                    return true;
                }
                return false;
            } catch (SQLException e) {
                logger.error("Error inserting energy summary for user {} on {}", s.getUserId(), s.getSummaryDate(), e);
                throw new DataAccessException("Failed to insert energy summary", e);
            }
        }
    }

    @Override
    public Map<String, Object> getAggregatedKPIs(Long userId, int days) {
        Map<String, Object> map = new HashMap<>();
        LocalDate startDate = LocalDate.now().minusDays(days);
        String sql = "SELECT " +
                     "COALESCE(SUM(solar_generated_kwh), 0) AS total_solar, " +
                     "COALESCE(SUM(grid_consumed_kwh), 0) AS total_grid, " +
                     "COALESCE(SUM(estimated_cost), 0) AS total_cost, " +
                     "COALESCE(SUM(estimated_savings), 0) AS total_savings, " +
                     "COALESCE(AVG(self_consumption_pct), 0) AS avg_self_consumption, " +
                     "COALESCE(SUM(co2_avoided_kg), 0) AS total_co2 " +
                     "FROM energy_summaries " +
                     "WHERE user_id = ? AND summary_date >= ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setDate(2, java.sql.Date.valueOf(startDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    map.put("totalSolarKwh", Math.round(rs.getDouble("total_solar") * 100.0) / 100.0);
                    map.put("totalGridKwh", Math.round(rs.getDouble("total_grid") * 100.0) / 100.0);
                    map.put("totalCost", Math.round(rs.getDouble("total_cost") * 100.0) / 100.0);
                    map.put("totalSavings", Math.round(rs.getDouble("total_savings") * 100.0) / 100.0);
                    map.put("avgSelfConsumption", Math.round(rs.getDouble("avg_self_consumption") * 10.0) / 10.0);
                    map.put("totalCo2Kg", Math.round(rs.getDouble("total_co2") * 100.0) / 100.0);
                }
            }
        } catch (SQLException e) {
            logger.error("Error computing aggregated KPIs for user {}", userId, e);
            throw new DataAccessException("Failed to calculate sustainability KPIs", e);
        }
        return map;
    }

    private EnergySummary mapResultSet(ResultSet rs) throws SQLException {
        EnergySummary s = new EnergySummary();
        s.setId(rs.getLong("id"));
        s.setUserId(rs.getLong("user_id"));
        java.sql.Date d = rs.getDate("summary_date");
        if (d != null) s.setSummaryDate(d.toLocalDate());
        s.setSolarGeneratedKwh(rs.getDouble("solar_generated_kwh"));
        s.setGridConsumedKwh(rs.getDouble("grid_consumed_kwh"));
        s.setEstimatedCost(rs.getDouble("estimated_cost"));
        s.setEstimatedSavings(rs.getDouble("estimated_savings"));
        s.setSelfConsumptionPct(rs.getDouble("self_consumption_pct"));
        s.setCo2AvoidedKg(rs.getDouble("co2_avoided_kg"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) s.setCreatedAt(ts.toLocalDateTime());
        return s;
    }
}
