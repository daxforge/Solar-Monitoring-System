package com.solar.servlet;

import com.solar.model.*;
import com.solar.service.AlertService;
import com.solar.service.DeviceService;
import com.solar.service.EnergyService;
import com.solar.service.MaintenanceService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Administrative Controller for in-depth Device Inspection, Health Score diagnostics, and Maintenance Timeline.
 */
@WebServlet(name = "DeviceDetailServlet", urlPatterns = "/admin/devices/detail")
public class DeviceDetailServlet extends HttpServlet {

    private DeviceService deviceService;
    private MaintenanceService maintenanceService;
    private AlertService alertService;
    private EnergyService energyService;

    @Override
    public void init() {
        this.deviceService = new DeviceService();
        this.maintenanceService = new MaintenanceService();
        this.alertService = new AlertService();
        this.energyService = new EnergyService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String idParam = req.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/admin/devices");
            return;
        }

        try {
            Long deviceId = Long.parseLong(idParam);
            EnergyDevice device = deviceService.getDeviceById(deviceId);
            DeviceHealthScore healthScore = maintenanceService.calculateHealthScore(device);
            List<MaintenanceTicket> tickets = maintenanceService.getTicketsByDevice(deviceId);
            List<Map<String, Object>> timeline = maintenanceService.getMaintenanceTimeline(deviceId);
            List<EnergyReading> recentReadings = energyService.getRecentReadings(deviceId, 10);
            List<Alert> alerts = alertService.getDeviceAlerts(deviceId);

            req.setAttribute("device", device);
            req.setAttribute("healthScore", healthScore);
            req.setAttribute("tickets", tickets);
            req.setAttribute("timeline", timeline);
            req.setAttribute("recentReadings", recentReadings);
            req.setAttribute("alerts", alerts);
            req.setAttribute("activeNav", "devices");

            req.getRequestDispatcher("/WEB-INF/views/admin/device_detail.jsp").forward(req, resp);
        } catch (Exception e) {
            req.getSession().setAttribute("flashError", "Device not found: " + e.getMessage());
            resp.sendRedirect(req.getContextPath() + "/admin/devices");
        }
    }
}
