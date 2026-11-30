<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Cost, Savings &amp; Sustainability" scope="request"/>
<c:set var="activeNav" value="savings" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Header Row with Date Range Filtering -->
            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:1.75rem; flex-wrap:wrap; gap:1rem;">
                <div>
                    <h1 style="font-size:1.6rem; font-weight:700; color:var(--text-main); margin-bottom:0.25rem;">
                        Cost, Savings &amp; Sustainability Dashboard
                    </h1>
                    <p style="color:var(--text-muted); font-size:0.9rem;">
                        Track your economic return on clean energy and environmental greenhouse gas avoidance.
                    </p>
                </div>

                <!-- Range Selector Controls -->
                <div style="display:flex; gap:0.5rem; align-items:center; flex-wrap:wrap;">
                    <a href="${pageContext.request.contextPath}/homeowner/savings?period=7d"
                       class="btn btn-sm ${activePeriod == '7d' ? 'btn-primary' : 'btn-secondary'}">
                        Last 7 Days
                    </a>
                    <a href="${pageContext.request.contextPath}/homeowner/savings?period=30d"
                       class="btn btn-sm ${activePeriod == '30d' ? 'btn-primary' : 'btn-secondary'}">
                        Last 30 Days
                    </a>
                    <button type="button" class="btn btn-sm ${activePeriod == 'custom' ? 'btn-primary' : 'btn-secondary'}"
                            onclick="document.getElementById('customRangeForm').classList.toggle('hidden');">
                        Custom Range
                    </button>
                </div>
            </div>

            <!-- Expandable Custom Date Range Filter Form -->
            <div id="customRangeForm" class="card ${activePeriod == 'custom' ? '' : 'hidden'}" style="margin-bottom:1.5rem; padding:1rem 1.5rem;">
                <form action="${pageContext.request.contextPath}/homeowner/savings" method="get" style="display:flex; gap:1.25rem; align-items:flex-end; flex-wrap:wrap;">
                    <input type="hidden" name="period" value="custom">
                    <div>
                        <label for="fromDate" style="font-size:0.8rem; margin-bottom:0.25rem; display:block;">Start Date</label>
                        <input type="date" id="fromDate" name="fromDate" value="${fromDate}" required style="padding:0.4rem 0.75rem;">
                    </div>
                    <div>
                        <label for="toDate" style="font-size:0.8rem; margin-bottom:0.25rem; display:block;">End Date</label>
                        <input type="date" id="toDate" name="toDate" value="${toDate}" required style="padding:0.4rem 0.75rem;">
                    </div>
                    <div>
                        <button type="submit" class="btn btn-primary btn-sm" style="padding:0.55rem 1.25rem;">Apply Filter</button>
                    </div>
                </form>
            </div>

            <!-- Sustainability & Economics KPI Metric Cards -->
            <div class="grid-4" style="margin-bottom:1.5rem;">
                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Solar Generated (Est.)</span>
                        <div class="kpi-icon" style="background:var(--solar-amber-light); color:var(--solar-amber);">
                            <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="5"></circle><line x1="12" y1="1" x2="12" y2="3"></line></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${scorecard.totalSolarKwh}"/></span>
                        <span class="kpi-unit">kWh</span>
                    </div>
                    <div><span class="kpi-trend trend-up"><c:out value="${scorecard.avgSelfConsumption}"/>% Self-Consumed</span></div>
                </div>

                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Grid Consumed (Est.)</span>
                        <div class="kpi-icon" style="background:var(--solar-sky-light); color:var(--solar-sky);">
                            <svg viewBox="0 0 24 24"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${scorecard.totalGridKwh}"/></span>
                        <span class="kpi-unit">kWh</span>
                    </div>
                    <div><span class="kpi-trend trend-neutral">Estimated Cost: $<c:out value="${scorecard.totalCost}"/></span></div>
                </div>

                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Financial Savings (Est.)</span>
                        <div class="kpi-icon" style="background:var(--solar-emerald-light); color:var(--solar-emerald);">
                            <svg viewBox="0 0 24 24"><path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number">$<c:out value="${scorecard.totalSavings}"/></span>
                        <span class="kpi-unit">Saved</span>
                    </div>
                    <div><span class="kpi-trend trend-up"><c:out value="${scorecard.savingsPercent}"/>% Cost Offset</span></div>
                </div>

                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">CO2 Avoided (Est.)</span>
                        <div class="kpi-icon" style="background:rgba(16, 185, 129, 0.15); color:#10b981;">
                            <svg viewBox="0 0 24 24"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${scorecard.totalCo2Kg}"/></span>
                        <span class="kpi-unit">kg CO2</span>
                    </div>
                    <div><span class="kpi-trend trend-up">&asymp; <c:out value="${scorecard.treesEquivalent}"/> Trees Planted</span></div>
                </div>
            </div>

            <!-- Charts Section -->
            <div class="grid-2" style="margin-bottom:1.5rem;">
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <span>Solar Generation vs. Grid Reliance (kWh)</span>
                        </div>
                        <span class="badge" style="font-size:0.75rem; color:var(--text-muted);">Estimated Telemetry</span>
                    </div>
                    <div style="height: 300px; width: 100%;">
                        <canvas id="energyBalanceChart"></canvas>
                    </div>
                </div>

                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <span>Cumulative Financial Savings &amp; CO2 Avoided</span>
                        </div>
                        <span class="badge" style="font-size:0.75rem; color:var(--text-muted);">$ and kg CO2</span>
                    </div>
                    <div style="height: 300px; width: 100%;">
                        <canvas id="savingsImpactChart"></canvas>
                    </div>
                </div>
            </div>

            <!-- Daily Historical Ledger Breakdown -->
            <div class="card table-card">
                <div class="table-toolbar">
                    <h3 style="font-size:1rem; font-weight:600;">Daily Energy &amp; Sustainability Ledger</h3>
                    <span style="font-size:0.8rem; color:var(--text-muted);">
                        * All figures calculated using current TOU tariff ($<c:out value="${currentTariff.ratePerKwh}"/>/kWh) and 0.75 kg CO2/kWh factor
                    </span>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Solar Harvest (kWh)</th>
                                <th>Grid Import (kWh)</th>
                                <th>Self-Consumption</th>
                                <th>Estimated Grid Cost</th>
                                <th>Estimated Savings</th>
                                <th>CO2 Avoided</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="s" items="${summaries}">
                                <tr>
                                    <td style="font-weight:600;"><c:out value="${s.summaryDate}"/></td>
                                    <td><span style="color:var(--solar-amber); font-weight:600;"><c:out value="${s.solarGeneratedKwh}"/></span> kWh</td>
                                    <td><c:out value="${s.gridConsumedKwh}"/> kWh</td>
                                    <td>
                                        <div style="display:flex; align-items:center; gap:0.5rem;">
                                            <div style="flex:1; max-width:60px; height:6px; background:var(--bg-surface-subtle); border-radius:3px; overflow:hidden;">
                                                <div style="width:${s.selfConsumptionPct}%; height:100%; background:var(--solar-emerald);"></div>
                                            </div>
                                            <span><c:out value="${s.selfConsumptionPct}"/>%</span>
                                        </div>
                                    </td>
                                    <td>$<c:out value="${s.estimatedCost}"/></td>
                                    <td style="color:var(--solar-emerald); font-weight:700;">+$<c:out value="${s.estimatedSavings}"/></td>
                                    <td><c:out value="${s.co2AvoidedKg}"/> kg</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        let chartData = { labels: [], solar: [], grid: [], cost: [], savings: [], co2: [] };
        try {
            chartData = JSON.parse('${chartDataJson}');
        } catch(e) {}

        const ctxBalance = document.getElementById('energyBalanceChart');
        if (ctxBalance && chartData.labels.length > 0) {
            new Chart(ctxBalance, {
                type: 'bar',
                data: {
                    labels: chartData.labels,
                    datasets: [
                        {
                            label: 'Solar Generated (kWh)',
                            data: chartData.solar,
                            backgroundColor: 'rgba(217, 119, 6, 0.8)',
                            borderColor: '#d97706',
                            borderRadius: 4
                        },
                        {
                            label: 'Grid Consumed (kWh)',
                            data: chartData.grid,
                            backgroundColor: 'rgba(59, 122, 109, 0.7)',
                            borderColor: '#3b7a6d',
                            borderRadius: 4
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { position: 'top' } },
                    scales: {
                        y: { beginAtZero: true, title: { display: true, text: 'Energy (kWh)' } }
                    }
                }
            });
        }

        const ctxSavings = document.getElementById('savingsImpactChart');
        if (ctxSavings && chartData.labels.length > 0) {
            new Chart(ctxSavings, {
                type: 'line',
                data: {
                    labels: chartData.labels,
                    datasets: [
                        {
                            label: 'Financial Savings ($)',
                            data: chartData.savings,
                            borderColor: '#2d6a5e',
                            backgroundColor: 'rgba(45, 106, 94, 0.12)',
                            fill: true,
                            tension: 0.35,
                            yAxisID: 'y'
                        },
                        {
                            label: 'CO2 Avoided (kg)',
                            data: chartData.co2,
                            borderColor: '#0e7490',
                            backgroundColor: 'transparent',
                            borderDash: [5, 5],
                            tension: 0.35,
                            yAxisID: 'y1'
                        }
                    ]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: false,
                    plugins: { legend: { position: 'top' } },
                    scales: {
                        y: {
                            type: 'linear',
                            display: true,
                            position: 'left',
                            title: { display: true, text: 'Savings ($)' },
                            beginAtZero: true
                        },
                        y1: {
                            type: 'linear',
                            display: true,
                            position: 'right',
                            title: { display: true, text: 'CO2 Avoided (kg)' },
                            grid: { drawOnChartArea: false },
                            beginAtZero: true
                        }
                    }
                }
            });
        }
    });
</script>
