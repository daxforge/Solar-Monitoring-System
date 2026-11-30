package com.solar.dao;

import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.MaintenanceTicket;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for hardware maintenance tickets and repair logs.
 */
public interface MaintenanceTicketDao {
    List<MaintenanceTicket> findAll();
    List<MaintenanceTicket> findByDeviceId(Long deviceId);
    List<MaintenanceTicket> findByStatus(TicketStatus status);
    Optional<MaintenanceTicket> findById(Long id);
    Optional<MaintenanceTicket> findByCode(String code);
    boolean create(MaintenanceTicket ticket);
    boolean update(MaintenanceTicket ticket);
    boolean updateStatus(Long id, TicketStatus status);
    int countOpenTickets();
}
