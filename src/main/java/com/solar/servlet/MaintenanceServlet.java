package com.solar.servlet;

import com.solar.enums.TicketSeverity;
import com.solar.enums.TicketStatus;
import com.solar.model.EnergyDevice;
import com.solar.model.MaintenanceTicket;
import com.solar.service.DeviceService;
import com.solar.service.MaintenanceService;
import com.solar.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Administrative Controller for Hardware Maintenance Center and service ticketing.
 */
@WebServlet(name = "MaintenanceServlet", urlPatterns = "/admin/maintenance")
public class MaintenanceServlet extends HttpServlet {

    private MaintenanceService maintenanceService;
    private DeviceService deviceService;

    @Override
    public void init() {
        this.maintenanceService = new MaintenanceService();
        this.deviceService = new DeviceService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String statusFilter = req.getParameter("status");
        List<MaintenanceTicket> tickets;

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !"ALL".equalsIgnoreCase(statusFilter)) {
            tickets = maintenanceService.getTicketsByStatus(TicketStatus.fromString(statusFilter));
        } else {
            tickets = maintenanceService.getAllTickets();
        }

        List<EnergyDevice> devices = deviceService.getAllDevices();
        int openCount = maintenanceService.getOpenTicketCount();

        req.setAttribute("tickets", tickets);
        req.setAttribute("devices", devices);
        req.setAttribute("openTicketCount", openCount);
        req.setAttribute("currentStatus", statusFilter != null ? statusFilter.toUpperCase() : "ALL");
        req.setAttribute("activeNav", "maintenance");

        req.getRequestDispatcher("/WEB-INF/views/admin/maintenance.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        try {
            if ("create".equalsIgnoreCase(action)) {
                String code = req.getParameter("ticketCode");
                Long deviceId = Long.parseLong(req.getParameter("deviceId"));
                String title = req.getParameter("title");
                String desc = req.getParameter("description");
                TicketSeverity severity = TicketSeverity.fromString(req.getParameter("severity"));
                String assignee = req.getParameter("assignedTo");

                maintenanceService.createTicket(code, deviceId, title, desc, severity, assignee);
                session.setAttribute(Constants.FLASH_SUCCESS, "Maintenance ticket " + code + " logged successfully.");
            } else if ("updateStatus".equalsIgnoreCase(action)) {
                Long id = Long.parseLong(req.getParameter("id"));
                TicketStatus status = TicketStatus.fromString(req.getParameter("status"));

                maintenanceService.updateStatus(id, status);
                session.setAttribute(Constants.FLASH_SUCCESS, "Ticket status transitioned to " + status.getLabel() + ".");
            }
        } catch (Exception e) {
            session.setAttribute(Constants.FLASH_ERROR, "Error updating maintenance ticket: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/admin/maintenance");
    }
}
