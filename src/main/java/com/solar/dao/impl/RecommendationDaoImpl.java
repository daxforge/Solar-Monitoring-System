package com.solar.dao.impl;

import com.solar.dao.RecommendationDao;
import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.exception.DataAccessException;
import com.solar.model.Recommendation;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of RecommendationDao.
 */
public class RecommendationDaoImpl implements RecommendationDao {
    private static final Logger logger = LoggerFactory.getLogger(RecommendationDaoImpl.class);
    private final DBConnection dbConnection;

    public RecommendationDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public RecommendationDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Recommendation> findByUserId(Long userId, RecommendationStatus statusFilter) {
        List<Recommendation> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, user_id, rule_key, title, reason, priority, estimated_saving, status, created_at, dismissed_at ")
                .append("FROM recommendations WHERE user_id = ? ");
        if (statusFilter != null) {
            sql.append("AND status = ? ");
        }
        sql.append("ORDER BY CASE priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 ELSE 4 END, created_at DESC");

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setLong(1, userId);
            if (statusFilter != null) {
                ps.setString(2, statusFilter.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving recommendations for user {}", userId, e);
            throw new DataAccessException("Failed to query recommendations", e);
        }
        return list;
    }

    @Override
    public List<Recommendation> findActiveByUserId(Long userId, int limit) {
        List<Recommendation> list = new ArrayList<>();
        String sql = "SELECT id, user_id, rule_key, title, reason, priority, estimated_saving, status, created_at, dismissed_at " +
                     "FROM recommendations WHERE user_id = ? AND status != 'DISMISSED' " +
                     "ORDER BY CASE priority WHEN 'HIGH' THEN 1 WHEN 'MEDIUM' THEN 2 WHEN 'LOW' THEN 3 ELSE 4 END, created_at DESC LIMIT ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error retrieving active recommendations for user {}", userId, e);
            throw new DataAccessException("Failed to query active recommendations", e);
        }
        return list;
    }

    @Override
    public Optional<Recommendation> findById(Long id) {
        String sql = "SELECT id, user_id, rule_key, title, reason, priority, estimated_saving, status, created_at, dismissed_at " +
                     "FROM recommendations WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding recommendation by id {}", id, e);
            throw new DataAccessException("Failed to query recommendation by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<Recommendation> findOpenByRule(Long userId, String ruleKey) {
        String sql = "SELECT id, user_id, rule_key, title, reason, priority, estimated_saving, status, created_at, dismissed_at " +
                     "FROM recommendations WHERE user_id = ? AND rule_key = ? AND status != 'DISMISSED' LIMIT 1";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setString(2, ruleKey);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding recommendation by rule {} for user {}", ruleKey, userId, e);
            throw new DataAccessException("Failed to query recommendation by rule", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean create(Recommendation r) {
        String sql = "INSERT INTO recommendations (user_id, rule_key, title, reason, priority, estimated_saving, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, r.getUserId());
            ps.setString(2, r.getRuleKey());
            ps.setString(3, r.getTitle());
            ps.setString(4, r.getReason());
            ps.setString(5, r.getPriority().name());
            ps.setDouble(6, r.getEstimatedSaving() != null ? r.getEstimatedSaving() : 0.0);
            ps.setString(7, r.getStatus().name());
            ps.setTimestamp(8, Timestamp.valueOf(r.getCreatedAt() != null ? r.getCreatedAt() : LocalDateTime.now()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) r.setId(gk.getLong(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error creating recommendation: {}", r.getTitle(), e);
            throw new DataAccessException("Failed to persist recommendation", e);
        }
    }

    @Override
    public boolean updateStatus(Long id, RecommendationStatus status) {
        String sql = "UPDATE recommendations SET status = ?, dismissed_at = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            if (status == RecommendationStatus.DISMISSED) {
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                ps.setNull(2, Types.TIMESTAMP);
            }
            ps.setLong(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating recommendation status for id {}", id, e);
            throw new DataAccessException("Failed to update recommendation status", e);
        }
    }

    @Override
    public boolean dismissAllForUser(Long userId) {
        String sql = "UPDATE recommendations SET status = 'DISMISSED', dismissed_at = ? WHERE user_id = ? AND status != 'DISMISSED'";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            ps.setLong(2, userId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            logger.error("Error dismissing recommendations for user {}", userId, e);
            throw new DataAccessException("Failed to dismiss recommendations", e);
        }
    }

    @Override
    public int countActiveByUserId(Long userId) {
        String sql = "SELECT COUNT(*) FROM recommendations WHERE user_id = ? AND status = 'NEW'";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error counting active recommendations for user {}", userId, e);
        }
        return 0;
    }

    private Recommendation mapResultSet(ResultSet rs) throws SQLException {
        Recommendation r = new Recommendation();
        r.setId(rs.getLong("id"));
        r.setUserId(rs.getLong("user_id"));
        r.setRuleKey(rs.getString("rule_key"));
        r.setTitle(rs.getString("title"));
        r.setReason(rs.getString("reason"));
        r.setPriority(RecommendationPriority.fromString(rs.getString("priority")));
        r.setEstimatedSaving(rs.getDouble("estimated_saving"));
        r.setStatus(RecommendationStatus.fromString(rs.getString("status")));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) r.setCreatedAt(ts.toLocalDateTime());
        Timestamp dts = rs.getTimestamp("dismissed_at");
        if (dts != null) r.setDismissedAt(dts.toLocalDateTime());
        return r;
    }
}
