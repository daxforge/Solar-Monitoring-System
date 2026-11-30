package com.solar.dao.impl;

import com.solar.dao.TariffDao;
import com.solar.enums.TariffCategory;
import com.solar.exception.DataAccessException;
import com.solar.model.TariffPeriod;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of TariffDao using PreparedStatement.
 */
public class TariffDaoImpl implements TariffDao {
    private static final Logger logger = LoggerFactory.getLogger(TariffDaoImpl.class);
    private final DBConnection dbConnection;

    public TariffDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public TariffDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<TariffPeriod> findAll() {
        List<TariffPeriod> list = new ArrayList<>();
        String sql = "SELECT id, name, category, start_time, end_time, rate_per_kwh, active, created_at FROM tariff_periods ORDER BY start_time ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving all tariff periods", e);
            throw new DataAccessException("Failed to query tariff periods", e);
        }
        return list;
    }

    @Override
    public List<TariffPeriod> findActive() {
        List<TariffPeriod> list = new ArrayList<>();
        String sql = "SELECT id, name, category, start_time, end_time, rate_per_kwh, active, created_at FROM tariff_periods WHERE active = TRUE ORDER BY start_time ASC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving active tariff periods", e);
            throw new DataAccessException("Failed to query active tariffs", e);
        }
        return list;
    }

    @Override
    public Optional<TariffPeriod> findById(Long id) {
        String sql = "SELECT id, name, category, start_time, end_time, rate_per_kwh, active, created_at FROM tariff_periods WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving tariff with ID {}", id, e);
            throw new DataAccessException("Failed to query tariff by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean create(TariffPeriod tariff) {
        String sql = "INSERT INTO tariff_periods (name, category, start_time, end_time, rate_per_kwh, active, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, tariff.getName());
            ps.setString(2, tariff.getCategory().name());
            ps.setTime(3, Time.valueOf(tariff.getStartTime()));
            ps.setTime(4, Time.valueOf(tariff.getEndTime()));
            ps.setDouble(5, tariff.getRatePerKwh());
            ps.setBoolean(6, tariff.isActive());
            ps.setTimestamp(7, Timestamp.valueOf(tariff.getCreatedAt() != null ? tariff.getCreatedAt() : LocalDateTime.now()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) tariff.setId(gk.getLong(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error creating tariff period: {}", tariff.getName(), e);
            throw new DataAccessException("Failed to persist tariff period", e);
        }
    }

    @Override
    public boolean update(TariffPeriod tariff) {
        String sql = "UPDATE tariff_periods SET name = ?, category = ?, start_time = ?, end_time = ?, rate_per_kwh = ?, active = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tariff.getName());
            ps.setString(2, tariff.getCategory().name());
            ps.setTime(3, Time.valueOf(tariff.getStartTime()));
            ps.setTime(4, Time.valueOf(tariff.getEndTime()));
            ps.setDouble(5, tariff.getRatePerKwh());
            ps.setBoolean(6, tariff.isActive());
            ps.setLong(7, tariff.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating tariff with ID {}", tariff.getId(), e);
            throw new DataAccessException("Failed to update tariff", e);
        }
    }

    @Override
    public boolean toggleActive(Long id, boolean active) {
        String sql = "UPDATE tariff_periods SET active = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error toggling tariff active state for ID {}", id, e);
            throw new DataAccessException("Failed to toggle tariff active state", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM tariff_periods WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting tariff ID {}", id, e);
            throw new DataAccessException("Failed to delete tariff", e);
        }
    }

    private TariffPeriod mapResultSet(ResultSet rs) throws SQLException {
        TariffPeriod t = new TariffPeriod();
        t.setId(rs.getLong("id"));
        t.setName(rs.getString("name"));
        t.setCategory(TariffCategory.fromString(rs.getString("category")));
        Time st = rs.getTime("start_time");
        if (st != null) t.setStartTime(st.toLocalTime());
        Time et = rs.getTime("end_time");
        if (et != null) t.setEndTime(et.toLocalTime());
        t.setRatePerKwh(rs.getDouble("rate_per_kwh"));
        t.setActive(rs.getBoolean("active"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) t.setCreatedAt(ts.toLocalDateTime());
        return t;
    }
}
