package com.solar.dao.impl;

import com.solar.dao.MaintenanceTicketDao;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.exception.DataAccessException;
import com.solar.model.MaintenanceTicket;
import com.solar.util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * JDBC implementation of MaintenanceTicketDao.
 */
public class MaintenanceTicketDaoImpl implements MaintenanceTicketDao {
    private static final Logger logger = LoggerFactory.getLogger(MaintenanceTicketDaoImpl.class);
    private final DBConnection dbConnection;

    public MaintenanceTicketDaoImpl() {
        this.dbConnection = DBConnection.getInstance();
    }

    public MaintenanceTicketDaoImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<MaintenanceTicket> findAll() {
        List<MaintenanceTicket> list = new ArrayList<>();
        String sql = "SELECT t.id, t.ticket_code, t.device_id, d.device_code, d.name AS device_name, " +
                     "t.title, t.description, t.severity, t.status, t.assigned_to, t.created_at, t.updated_at, t.resolved_at " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "ORDER BY CASE t.status WHEN 'OPEN' THEN 1 WHEN 'IN_PROGRESS' THEN 2 WHEN 'RESOLVED' THEN 3 ELSE 4 END, t.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Error retrieving maintenance tickets", e);
            throw new DataAccessException("Failed to query maintenance tickets", e);
        }
        return list;
    }

    @Override
    public List<MaintenanceTicket> findByDeviceId(Long deviceId) {
        List<MaintenanceTicket> list = new ArrayList<>();
        String sql = "SELECT t.id, t.ticket_code, t.device_id, d.device_code, d.name AS device_name, " +
                     "t.title, t.description, t.severity, t.status, t.assigned_to, t.created_at, t.updated_at, t.resolved_at " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.device_id = ? ORDER BY t.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, deviceId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding tickets for device {}", deviceId, e);
            throw new DataAccessException("Failed to query tickets for device", e);
        }
        return list;
    }

    @Override
    public List<MaintenanceTicket> findByStatus(TicketStatus status) {
        List<MaintenanceTicket> list = new ArrayList<>();
        String sql = "SELECT t.id, t.ticket_code, t.device_id, d.device_code, d.name AS device_name, " +
                     "t.title, t.description, t.severity, t.status, t.assigned_to, t.created_at, t.updated_at, t.resolved_at " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.status = ? ORDER BY t.created_at DESC";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding tickets with status {}", status, e);
            throw new DataAccessException("Failed to query tickets by status", e);
        }
        return list;
    }

    @Override
    public Optional<MaintenanceTicket> findById(Long id) {
        String sql = "SELECT t.id, t.ticket_code, t.device_id, d.device_code, d.name AS device_name, " +
                     "t.title, t.description, t.severity, t.status, t.assigned_to, t.created_at, t.updated_at, t.resolved_at " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding ticket with ID {}", id, e);
            throw new DataAccessException("Failed to query ticket by ID", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<MaintenanceTicket> findByCode(String code) {
        String sql = "SELECT t.id, t.ticket_code, t.device_id, d.device_code, d.name AS device_name, " +
                     "t.title, t.description, t.severity, t.status, t.assigned_to, t.created_at, t.updated_at, t.resolved_at " +
                     "FROM maintenance_tickets t " +
                     "JOIN devices d ON t.device_id = d.id " +
                     "WHERE t.ticket_code = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error finding ticket with code {}", code, e);
            throw new DataAccessException("Failed to query ticket by code", e);
        }
        return Optional.empty();
    }

    @Override
    public boolean create(MaintenanceTicket t) {
        String sql = "INSERT INTO maintenance_tickets (ticket_code, device_id, title, description, severity, status, assigned_to, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getTicketCode());
            ps.setLong(2, t.getDeviceId());
            ps.setString(3, t.getTitle());
            ps.setString(4, t.getDescription());
            ps.setString(5, t.getSeverity().name());
            ps.setString(6, t.getStatus().name());
            ps.setString(7, t.getAssignedTo());
            ps.setTimestamp(8, Timestamp.valueOf(t.getCreatedAt() != null ? t.getCreatedAt() : LocalDateTime.now()));
            ps.setTimestamp(9, Timestamp.valueOf(t.getUpdatedAt() != null ? t.getUpdatedAt() : LocalDateTime.now()));

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet gk = ps.getGeneratedKeys()) {
                    if (gk.next()) t.setId(gk.getLong(1));
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            logger.error("Error creating maintenance ticket: {}", t.getTicketCode(), e);
            throw new DataAccessException("Failed to persist maintenance ticket", e);
        }
    }

    @Override
    public boolean update(MaintenanceTicket t) {
        String sql = "UPDATE maintenance_tickets SET title = ?, description = ?, severity = ?, status = ?, assigned_to = ?, " +
                     "updated_at = ?, resolved_at = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getTitle());
            ps.setString(2, t.getDescription());
            ps.setString(3, t.getSeverity().name());
            ps.setString(4, t.getStatus().name());
            ps.setString(5, t.getAssignedTo());
            ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            if (t.getStatus() == TicketStatus.RESOLVED || t.getStatus() == TicketStatus.CLOSED) {
                ps.setTimestamp(7, Timestamp.valueOf(t.getResolvedAt() != null ? t.getResolvedAt() : LocalDateTime.now()));
            } else {
                ps.setNull(7, Types.TIMESTAMP);
            }
            ps.setLong(8, t.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating ticket with ID {}", t.getId(), e);
            throw new DataAccessException("Failed to update maintenance ticket", e);
        }
    }

    @Override
    public boolean updateStatus(Long id, TicketStatus status) {
        String sql = "UPDATE maintenance_tickets SET status = ?, updated_at = ?, resolved_at = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            if (status == TicketStatus.RESOLVED || status == TicketStatus.CLOSED) {
                ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            } else {
                ps.setNull(3, Types.TIMESTAMP);
            }
            ps.setLong(4, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating status for ticket ID {}", id, e);
            throw new DataAccessException("Failed to update ticket status", e);
        }
    }

    @Override
    public int countOpenTickets() {
        String sql = "SELECT COUNT(*) FROM maintenance_tickets WHERE status IN ('OPEN', 'IN_PROGRESS')";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            logger.error("Error counting open tickets", e);
        }
        return 0;
    }

    private MaintenanceTicket mapResultSet(ResultSet rs) throws SQLException {
        MaintenanceTicket t = new MaintenanceTicket();
        t.setId(rs.getLong("id"));
        t.setTicketCode(rs.getString("ticket_code"));
        t.setDeviceId(rs.getLong("device_id"));
        t.setDeviceCode(rs.getString("device_code"));
        t.setDeviceName(rs.getString("device_name"));
        t.setTitle(rs.getString("title"));
        t.setDescription(rs.getString("description"));
        t.setSeverity(TicketSeverity.fromString(rs.getString("severity")));
        t.setStatus(TicketStatus.fromString(rs.getString("status")));
        t.setAssignedTo(rs.getString("assigned_to"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) t.setCreatedAt(ts.toLocalDateTime());
        Timestamp uts = rs.getTimestamp("updated_at");
        if (uts != null) t.setUpdatedAt(uts.toLocalDateTime());
        Timestamp rts = rs.getTimestamp("resolved_at");
        if (rts != null) t.setResolvedAt(rts.toLocalDateTime());
        return t;
    }
}
