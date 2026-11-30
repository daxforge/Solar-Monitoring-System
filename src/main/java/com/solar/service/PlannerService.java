package com.solar.service;

import com.solar.dao.DeviceDao;
import com.solar.dao.RecommendationDao;
import com.solar.dao.impl.DeviceDaoImpl;
import com.solar.dao.impl.RecommendationDaoImpl;
import com.solar.enums.DeviceStatus;
import com.solar.enums.RecommendationPriority;
import com.solar.enums.RecommendationStatus;
import com.solar.enums.TariffCategory;
import com.solar.model.EnergyDevice;
import com.solar.model.Recommendation;
import com.solar.model.TariffPeriod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * Smart Energy Planner: Explainable rule-based recommendation engine for solar homeowners.
 * Uses real-time photovoltaic telemetry, household load, battery storage, and dynamic tariffs.
 */
public class PlannerService {
    private static final Logger logger = LoggerFactory.getLogger(PlannerService.class);

    private final RecommendationDao recommendationDao;
    private final DeviceDao deviceDao;
    private final TariffService tariffService;

    public PlannerService() {
        this.recommendationDao = new RecommendationDaoImpl();
        this.deviceDao = new DeviceDaoImpl();
        this.tariffService = new TariffService();
    }

    public PlannerService(RecommendationDao recommendationDao, DeviceDao deviceDao, TariffService tariffService) {
        this.recommendationDao = recommendationDao;
        this.deviceDao = deviceDao;
        this.tariffService = tariffService;
    }

    public List<Recommendation> getRecommendationsForUser(Long userId, RecommendationStatus filter) {
        return recommendationDao.findByUserId(userId, filter);
    }

    public List<Recommendation> getActiveRecommendations(Long userId, int limit) {
        return recommendationDao.findActiveByUserId(userId, limit);
    }

    public int getUnreadRecommendationCount(Long userId) {
        return recommendationDao.countActiveByUserId(userId);
    }

    public boolean markViewed(Long recommendationId) {
        return recommendationDao.updateStatus(recommendationId, RecommendationStatus.VIEWED);
    }

    public boolean dismiss(Long recommendationId) {
        return recommendationDao.updateStatus(recommendationId, RecommendationStatus.DISMISSED);
    }

    public boolean dismissAll(Long userId) {
        return recommendationDao.dismissAllForUser(userId);
    }

    /**
     * Evaluates current system telemetry against explainable rule models and generates or refreshes recommendations.
     */
    public List<Recommendation> evaluateRules(Long userId, Double prodKw, Double consKw, Double battPct, LocalTime time) {
        if (userId == null) return Collections.emptyList();
        if (prodKw == null) prodKw = 0.0;
        if (consKw == null) consKw = 0.0;
        if (battPct == null) battPct = 50.0;
        if (time == null) time = LocalTime.now();

        List<Recommendation> generated = new ArrayList<>();
        TariffPeriod currentTariff = tariffService.getCurrentActiveTariff(time);
        Optional<TariffPeriod> upcomingTariff = tariffService.getUpcomingTariff(time, 90);
        List<EnergyDevice> devices = deviceDao.findByOwnerId(userId);

        // RULE 1: Solar Production Surplus -> Charge Battery
        if (prodKw > (consKw * 1.25) && prodKw > 2.0 && battPct < 88.0) {
            double surplusKw = prodKw - consKw;
            double saving = Math.round((surplusKw * currentTariff.getRatePerKwh() * 1.5) * 100.0) / 100.0;
            saveOrRefreshRule(userId, "SOLAR_SURPLUS",
                    "Solar production is high; charge the battery now",
                    String.format("Generating %.2f kW against %.2f kW household draw (%.2f kW surplus). Storing clean energy now will prevent grid import during upcoming peak hours.",
                            prodKw, consKw, surplusKw),
                    RecommendationPriority.MEDIUM,
                    saving,
                    generated);
        }

        // RULE 2: Peak Tariff Active or Starting Soon -> Reduce Non-Essential Load
        boolean isPeakNow = currentTariff.getCategory() == TariffCategory.PEAK;
        boolean peakUpcoming = upcomingTariff.isPresent() && upcomingTariff.get().getCategory() == TariffCategory.PEAK;
        if ((isPeakNow || peakUpcoming) && consKw > 2.5) {
            double peakRate = isPeakNow ? currentTariff.getRatePerKwh() : upcomingTariff.get().getRatePerKwh();
            double saving = Math.round((consKw * 0.4 * peakRate * 2.0) * 100.0) / 100.0;
            String timingText = isPeakNow ? "Peak demand tariff ($" + peakRate + "/kWh) is currently active."
                    : "Peak tariff ($" + peakRate + "/kWh) starts at " + upcomingTariff.get().getStartTime() + ".";

            saveOrRefreshRule(userId, "PEAK_TARIFF_APPROACH",
                    "Peak tariff starts soon; reduce non-essential load",
                    timingText + " Defer high-draw loads (washing machine, dishwasher, EV charging) or rely on stored battery capacity to minimize costs.",
                    RecommendationPriority.HIGH,
                    saving,
                    generated);
        }

        // RULE 3: Low Battery Reserve -> Preserve Stored Energy
        if (battPct < 20.0 && prodKw < 1.5) {
            saveOrRefreshRule(userId, "LOW_BATTERY_RESERVE",
                    "Battery reserve is below 20%; preserve stored energy",
                    String.format("Storage capacity is at %.1f%% with low solar replenishment. Switch essential circuits to grid baseline to avoid deep discharge degradation.",
                            battPct),
                    RecommendationPriority.HIGH,
                    0.0,
                    generated);
        }

        // RULE 4: Hardware Anomaly -> Device Offline or Maintenance
        for (EnergyDevice dev : devices) {
            if (dev.getStatus() == DeviceStatus.OFFLINE || dev.getStatus() == DeviceStatus.MAINTENANCE) {
                String ruleKey = "HARDWARE_ANOMALY_" + dev.getDeviceCode();
                double lostYieldSaving = Math.round((dev.getCapacityKw() * 4.0 * currentTariff.getRatePerKwh()) * 100.0) / 100.0;
                saveOrRefreshRule(userId, ruleKey,
                        "Device " + dev.getDeviceCode() + " is offline; schedule maintenance",
                        String.format("%s (%s) is currently %s at %s. Inspect circuit breakers, wiring, or open a service ticket to restore generation.",
                                dev.getName(), dev.getDeviceCode(), dev.getStatus().getLabel(), dev.getLocation()),
                        RecommendationPriority.HIGH,
                        lostYieldSaving,
                        generated);
            }
        }

        // RULE 5: Off-Peak Charging Window Opportunity
        if (currentTariff.getCategory() == TariffCategory.OFF_PEAK && battPct < 65.0 && (time.getHour() >= 22 || time.getHour() < 6)) {
            double saving = Math.round((3.0 * (0.35 - currentTariff.getRatePerKwh())) * 100.0) / 100.0;
            saveOrRefreshRule(userId, "OFF_PEAK_OPPORTUNITY",
                    "Off-peak tariff active; optimal window for high-load appliances",
                    String.format("Current off-peak grid rate is $%.3f/kWh. Optimal window to top-up battery or run overnight thermal appliances before morning peak.",
                            currentTariff.getRatePerKwh()),
                    RecommendationPriority.LOW,
                    saving,
                    generated);
        }

        return generated;
    }

    private void saveOrRefreshRule(Long userId, String ruleKey, String title, String reason,
                                   RecommendationPriority priority, double saving, List<Recommendation> outList) {
        Optional<Recommendation> existing = recommendationDao.findOpenByRule(userId, ruleKey);
        if (existing.isEmpty()) {
            Recommendation r = new Recommendation(null, userId, ruleKey, title, reason, priority, saving,
                    RecommendationStatus.NEW, LocalDateTime.now(), null);
            recommendationDao.create(r);
            outList.add(r);
        } else {
            outList.add(existing.get());
        }
    }
}
