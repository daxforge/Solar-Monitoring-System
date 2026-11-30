package com.solar.servlet;

import com.solar.model.EnergySummary;
import com.solar.model.TariffPeriod;
import com.solar.model.User;
import com.solar.service.SustainabilityService;
import com.solar.service.TariffService;
import com.solar.util.Constants;
import com.solar.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * Controller for Cost, Savings & Sustainability Dashboard.
 */
@WebServlet(name = "SustainabilityServlet", urlPatterns = "/homeowner/savings")
public class SustainabilityServlet extends HttpServlet {

    private SustainabilityService sustainabilityService;
    private TariffService tariffService;

    @Override
    public void init() {
        this.sustainabilityService = new SustainabilityService();
        this.tariffService = new TariffService();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute(Constants.SESSION_USER);
        Long ownerId = currentUser.getId();

        String period = req.getParameter("period");
        if (period == null || period.trim().isEmpty()) {
            period = "7d";
        }

        LocalDate toDate = LocalDate.now();
        LocalDate fromDate;
        int days = 7;

        if ("30d".equalsIgnoreCase(period)) {
            days = 30;
            fromDate = toDate.minusDays(29);
        } else if ("custom".equalsIgnoreCase(period)) {
            String fromStr = req.getParameter("fromDate");
            String toStr = req.getParameter("toDate");
            try {
                fromDate = (fromStr != null && !fromStr.isEmpty()) ? LocalDate.parse(fromStr) : toDate.minusDays(7);
                toDate = (toStr != null && !toStr.isEmpty()) ? LocalDate.parse(toStr) : LocalDate.now();
            } catch (Exception e) {
                fromDate = toDate.minusDays(7);
            }
            days = (int) java.time.temporal.ChronoUnit.DAYS.between(fromDate, toDate) + 1;
            if (days <= 0) days = 7;
        } else {
            period = "7d";
            days = 7;
            fromDate = toDate.minusDays(6);
        }

        List<EnergySummary> summaries = sustainabilityService.getSummariesForRange(ownerId, fromDate, toDate);
        Map<String, Object> scorecard = sustainabilityService.getSustainabilityScorecard(ownerId, days);
        TariffPeriod currentTariff = tariffService.getCurrentActiveTariff();

        // Chart data preparation
        List<String> labels = new ArrayList<>();
        List<Double> solarYield = new ArrayList<>();
        List<Double> gridUsage = new ArrayList<>();
        List<Double> costData = new ArrayList<>();
        List<Double> savingsData = new ArrayList<>();
        List<Double> co2Data = new ArrayList<>();

        for (EnergySummary s : summaries) {
            labels.add(s.getSummaryDate().toString().substring(5)); // MM-DD
            solarYield.add(s.getSolarGeneratedKwh());
            gridUsage.add(s.getGridConsumedKwh());
            costData.add(s.getEstimatedCost());
            savingsData.add(s.getEstimatedSavings());
            co2Data.add(s.getCo2AvoidedKg());
        }

        Map<String, Object> chartJsonMap = new HashMap<>();
        chartJsonMap.put("labels", labels);
        chartJsonMap.put("solar", solarYield);
        chartJsonMap.put("grid", gridUsage);
        chartJsonMap.put("cost", costData);
        chartJsonMap.put("savings", savingsData);
        chartJsonMap.put("co2", co2Data);

        req.setAttribute("summaries", summaries);
        req.setAttribute("scorecard", scorecard);
        req.setAttribute("currentTariff", currentTariff);
        req.setAttribute("activePeriod", period);
        req.setAttribute("fromDate", fromDate);
        req.setAttribute("toDate", toDate);
        req.setAttribute("chartDataJson", JsonUtil.toJson(chartJsonMap));
        req.setAttribute("activeNav", "savings");

        req.getRequestDispatcher("/WEB-INF/views/homeowner/sustainability.jsp").forward(req, resp);
    }
}
