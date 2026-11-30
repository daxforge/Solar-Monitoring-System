package com.solar.servlet;

import com.solar.enums.TariffCategory;
import com.solar.model.TariffPeriod;
import com.solar.model.User;
import com.solar.service.TariffService;
import com.solar.util.Constants;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalTime;
import java.util.List;

/**
 * Controller for Admin Time-of-Use (TOU) Tariff Management.
 */
@WebServlet(name = "TariffServlet", urlPatterns = "/admin/tariffs")
public class TariffServlet extends HttpServlet {

    private TariffService tariffService;

    @Override
    public void init() {
        this.tariffService = new TariffService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<TariffPeriod> tariffs = tariffService.getAllTariffs();
        TariffPeriod activeNow = tariffService.getCurrentActiveTariff();

        req.setAttribute("tariffs", tariffs);
        req.setAttribute("activeTariffNow", activeNow);
        req.setAttribute("activeNav", "tariffs");

        req.getRequestDispatcher("/WEB-INF/views/admin/tariffs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        try {
            if ("create".equalsIgnoreCase(action)) {
                String name = req.getParameter("name");
                TariffCategory category = TariffCategory.fromString(req.getParameter("category"));
                LocalTime startTime = LocalTime.parse(req.getParameter("startTime"));
                LocalTime endTime = LocalTime.parse(req.getParameter("endTime"));
                Double rate = Double.parseDouble(req.getParameter("ratePerKwh"));
                boolean active = "true".equalsIgnoreCase(req.getParameter("active")) || "on".equalsIgnoreCase(req.getParameter("active"));

                tariffService.createTariff(name, category, startTime, endTime, rate, active);
                session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period '" + name + "' created successfully.");
            } else if ("update".equalsIgnoreCase(action)) {
                Long id = Long.parseLong(req.getParameter("id"));
                String name = req.getParameter("name");
                TariffCategory category = TariffCategory.fromString(req.getParameter("category"));
                LocalTime startTime = LocalTime.parse(req.getParameter("startTime"));
                LocalTime endTime = LocalTime.parse(req.getParameter("endTime"));
                Double rate = Double.parseDouble(req.getParameter("ratePerKwh"));
                boolean active = "true".equalsIgnoreCase(req.getParameter("active")) || "on".equalsIgnoreCase(req.getParameter("active"));

                tariffService.updateTariff(id, name, category, startTime, endTime, rate, active);
                session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period updated successfully.");
            } else if ("toggle".equalsIgnoreCase(action)) {
                Long id = Long.parseLong(req.getParameter("id"));
                boolean active = Boolean.parseBoolean(req.getParameter("active"));
                tariffService.toggleActive(id, active);
                session.setAttribute(Constants.FLASH_SUCCESS, "Tariff status updated.");
            } else if ("delete".equalsIgnoreCase(action)) {
                Long id = Long.parseLong(req.getParameter("id"));
                tariffService.deleteTariff(id);
                session.setAttribute(Constants.FLASH_SUCCESS, "Tariff period deleted.");
            }
        } catch (Exception e) {
            session.setAttribute(Constants.FLASH_ERROR, "Error processing tariff: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/admin/tariffs");
    }
}
