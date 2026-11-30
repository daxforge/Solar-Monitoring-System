package com.solar.dao;

import com.solar.dao.impl.MaintenanceTicketDaoImpl;
import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.MaintenanceTicket;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests verifying PreparedStatement queries on maintenance_tickets table.
 */
class MaintenanceTicketDaoIntegrationTest {

    private MaintenanceTicketDao ticketDao;

    @BeforeEach
    void setUp() {
        ticketDao = new MaintenanceTicketDaoImpl();
    }

    @Test
    @DisplayName("Should retrieve seeded maintenance tickets with device joins")
    void testFindAllAndDeviceJoin() {
        List<MaintenanceTicket> tickets = ticketDao.findAll();
        assertNotNull(tickets);
        assertFalse(tickets.isEmpty(), "Seeded maintenance tickets should exist");

        MaintenanceTicket first = tickets.get(0);
        assertNotNull(first.getTicketCode());
        assertNotNull(first.getDeviceCode(), "Device join should populate deviceCode");
    }

    @Test
    @DisplayName("Should create ticket and transition status workflow")
    void testTicketWorkflow() {
        String testCode = "TCK-TEST-" + System.currentTimeMillis();
        MaintenanceTicket ticket = new MaintenanceTicket(
                null,
                testCode,
                1L, // Device 1
                null, null,
                "Inverter Ingress Seal Inspection",
                "Periodic thermal seal integrity test",
                TicketSeverity.MEDIUM,
                TicketStatus.OPEN,
                "Tech Taylor",
                LocalDateTime.now(),
                LocalDateTime.now(),
                null
        );

        boolean created = ticketDao.create(ticket);
        assertTrue(created);
        assertNotNull(ticket.getId());

        // Find by code
        Optional<MaintenanceTicket> found = ticketDao.findByCode(testCode);
        assertTrue(found.isPresent());
        assertEquals(TicketStatus.OPEN, found.get().getStatus());

        // Update status to RESOLVED
        boolean updated = ticketDao.updateStatus(ticket.getId(), TicketStatus.RESOLVED);
        assertTrue(updated);

        Optional<MaintenanceTicket> resolved = ticketDao.findById(ticket.getId());
        assertTrue(resolved.isPresent());
        assertEquals(TicketStatus.RESOLVED, resolved.get().getStatus());
        assertNotNull(resolved.get().getResolvedAt(), "Resolution timestamp should be set");
    }
}
