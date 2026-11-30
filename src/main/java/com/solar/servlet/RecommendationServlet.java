package com.solar.servlet;

import com.solar.enums.RecommendationStatus;
import com.solar.model.Recommendation;
import com.solar.model.StorageStatus;
import com.solar.model.TariffPeriod;
import com.solar.model.User;
import com.solar.service.EnergyService;
import com.solar.service.PlannerService;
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
import java.util.Map;
import java.util.Optional;

/**
 * Controller for Homeowner Smart Energy Planner & Explainable Recommendations.
 */
@WebServlet(name = "RecommendationServlet", urlPatterns = "/homeowner/recommendations")
public class RecommendationServlet extends HttpServlet {

    private PlannerService plannerService;
    private EnergyService energyService;
    private TariffService tariffService;

    @Override
    public void init() {
        this.plannerService = new PlannerService();
        this.energyService = new EnergyService();
        this.tariffService = new TariffService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        Long ownerId = currentUser.getId();

        // 1. Evaluate current live telemetry to refresh dynamic rule advice
        Map<String, Object> metrics = energyService.getHomeownerDashboardMetrics(ownerId);
        Double currentProdKw = (Double) metrics.getOrDefault("currentProdKw", 0.0);
        Double currentConsKw = (Double) metrics.getOrDefault("todayConsKwh", 0.0);
        Double battPct = (Double) metrics.getOrDefault("batteryPercent", 50.0);

        plannerService.evaluateRules(ownerId, currentProdKw, currentConsKw, battPct, LocalTime.now());

        // 2. Filter parameter
        String filterParam = req.getParameter("filter");
        RecommendationStatus statusFilter = null;
        if (filterParam != null && !filterParam.trim().isEmpty() && !"ALL".equalsIgnoreCase(filterParam)) {
            statusFilter = RecommendationStatus.fromString(filterParam);
        }

        List<Recommendation> recommendations = plannerService.getRecommendationsForUser(ownerId, statusFilter);
        TariffPeriod activeTariff = tariffService.getCurrentActiveTariff();
        Optional<TariffPeriod> upcomingTariff = tariffService.getUpcomingTariff(LocalTime.now(), 90);

        req.setAttribute("recommendations", recommendations);
        req.setAttribute("currentFilter", filterParam != null ? filterParam.toUpperCase() : "ALL");
        req.setAttribute("activeTariff", activeTariff);
        req.setAttribute("upcomingTariff", upcomingTariff.orElse(null));
        req.setAttribute("metrics", metrics);
        req.setAttribute("activeNav", "planner");

        req.getRequestDispatcher("/WEB-INF/views/homeowner/recommendations.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        String action = req.getParameter("action");
        String idParam = req.getParameter("id");

        try {
            if ("dismiss".equalsIgnoreCase(action) && idParam != null) {
                Long id = Long.parseLong(idParam);
                plannerService.dismiss(id);
                session.setAttribute(Constants.FLASH_SUCCESS, "Recommendation dismissed.");
            } else if ("view".equalsIgnoreCase(action) && idParam != null) {
                Long id = Long.parseLong(idParam);
                plannerService.markViewed(id);
            } else if ("dismissAll".equalsIgnoreCase(action)) {
                plannerService.dismissAll(currentUser.getId());
                session.setAttribute(Constants.FLASH_SUCCESS, "All active recommendations dismissed.");
            }
        } catch (Exception e) {
            session.setAttribute(Constants.FLASH_ERROR, "Error updating recommendation: " + e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/homeowner/recommendations");
    }
}
