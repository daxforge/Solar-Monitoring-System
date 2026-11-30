<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Tariff Governance" scope="request"/>
<c:set var="activeNav" value="tariffs" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Header Row -->
            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:1.75rem; flex-wrap:wrap; gap:1rem;">
                <div>
                    <h1 style="font-size:1.6rem; font-weight:700; color:var(--text-main); margin-bottom:0.25rem;">
                        Time-of-Use (TOU) Tariff Governance
                    </h1>
                    <p style="color:var(--text-muted); font-size:0.9rem;">
                        Configure electricity pricing schedules, peak demand tiers, and rates used by the Smart Energy Planner.
                    </p>
                </div>

                <div>
                    <button type="button" class="btn btn-primary" onclick="openAddTariffModal()">
                        + Add Tariff Period
                    </button>
                </div>
            </div>

            <!-- Current Active Tariff Callout Card -->
            <div class="card" style="margin-bottom:1.5rem; background:var(--bg-surface-subtle); border-left: 3px solid var(--solar-amber);">
                <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem;">
                    <div>
                        <div style="font-size:0.8rem; text-transform:uppercase; letter-spacing:0.05em; color:var(--text-muted);">Real-Time Active Tariff Window</div>
                        <div style="display:flex; align-items:center; gap:0.75rem; margin-top:0.35rem;">
                            <span style="font-size:1.35rem; font-weight:700; color:var(--text-main);"><c:out value="${activeTariffNow.name}"/></span>
                            <span class="status-chip ${activeTariffNow.category.cssClass}"><c:out value="${activeTariffNow.category.displayName}"/></span>
                            <span style="font-weight:700; font-size:1.1rem; color:var(--solar-amber);">$<c:out value="${activeTariffNow.ratePerKwh}"/> / kWh</span>
                        </div>
                    </div>
                    <div style="font-size:0.85rem; color:var(--text-muted);">
                        Time bounds: <strong><c:out value="${activeTariffNow.startTime}"/> &ndash; <c:out value="${activeTariffNow.endTime}"/></strong>
                    </div>
                </div>
            </div>

            <!-- Tariff Schedules Table -->
            <div class="card table-card">
                <div class="table-toolbar">
                    <h3 style="font-size:1rem; font-weight:600;">Configured Tariff Schedules</h3>
                    <span style="font-size:0.8rem; color:var(--text-muted);"><c:out value="${tariffs.size()}"/> Pricing Tiers</span>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Tier Name</th>
                                <th>Category</th>
                                <th>Start Time</th>
                                <th>End Time</th>
                                <th>Rate ($ / kWh)</th>
                                <th>Status</th>
                                <th style="text-align:right;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="t" items="${tariffs}">
                                <tr>
                                    <td style="font-weight:600; color:var(--text-main);"><c:out value="${t.name}"/></td>
                                    <td><span class="status-chip ${t.category.cssClass}"><c:out value="${t.category.displayName}"/></span></td>
                                    <td><code><c:out value="${t.startTime}"/></code></td>
                                    <td><code><c:out value="${t.endTime}"/></code></td>
                                    <td style="font-weight:700; color:var(--text-main);">$<c:out value="${t.ratePerKwh}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${t.active}">
                                                <span class="chip-status-resolved">ACTIVE</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="chip-status-closed">INACTIVE</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td style="text-align:right;">
                                        <div style="display:flex; justify-content:flex-end; gap:0.5rem;">
                                            <form action="${pageContext.request.contextPath}/admin/tariffs" method="post" style="display:inline;">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                <input type="hidden" name="action" value="toggle">
                                                <input type="hidden" name="id" value="${t.id}">
                                                <input type="hidden" name="active" value="${!t.active}">
                                                <button type="submit" class="btn btn-secondary btn-sm" title="${t.active ? 'Deactivate' : 'Activate'}">
                                                    <c:out value="${t.active ? 'Deactivate' : 'Activate'}"/>
                                                </button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<!-- Modal: Add Tariff Period -->
<div id="addTariffModal" class="modal-overlay">
    <div class="modal-box">
        <div style="padding:1.25rem 1.5rem; border-bottom:1px solid var(--border-subtle); display:flex; justify-content:space-between; align-items:center;">
            <h3 style="font-size:1.1rem; font-weight:700;">Add Tariff Period</h3>
            <button type="button" class="icon-btn" onclick="closeAddTariffModal()">&times;</button>
        </div>

        <form action="${pageContext.request.contextPath}/admin/tariffs" method="post" style="padding:1.5rem;" onsubmit="return validateTariffForm(this)">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="action" value="create">

            <div style="margin-bottom:1rem;">
                <label for="tariffName">Tariff Schedule Name</label>
                <input type="text" id="tariffName" name="name" placeholder="e.g. Peak Evening Demand" required minlength="3">
            </div>

            <div style="margin-bottom:1rem;">
                <label for="tariffCategory">Category Tier</label>
                <select id="tariffCategory" name="category" required>
                    <option value="OFF_PEAK">Off-Peak (Low Cost / Night)</option>
                    <option value="STANDARD" selected>Standard (Daytime Baseline)</option>
                    <option value="PEAK">Peak Demand (High Evening Surge)</option>
                </select>
            </div>

            <div style="display:grid; grid-template-columns:1fr 1fr; gap:1rem; margin-bottom:1rem;">
                <div>
                    <label for="startTime">Start Time (HH:MM)</label>
                    <input type="time" id="startTime" name="startTime" required>
                </div>
                <div>
                    <label for="endTime">End Time (HH:MM)</label>
                    <input type="time" id="endTime" name="endTime" required>
                </div>
            </div>

            <div style="margin-bottom:1.5rem;">
                <label for="ratePerKwh">Rate ($ per kWh)</label>
                <input type="number" step="0.0001" min="0.0001" max="10.0" id="ratePerKwh" name="ratePerKwh" placeholder="0.3650" required>
            </div>

            <div style="margin-bottom:1.5rem; display:flex; align-items:center; gap:0.5rem;">
                <input type="checkbox" id="activeCheckbox" name="active" value="true" checked style="width:auto;">
                <label for="activeCheckbox" style="margin-bottom:0; cursor:pointer;">Enable this tariff immediately</label>
            </div>

            <div style="display:flex; justify-content:flex-end; gap:0.75rem; border-top:1px solid var(--border-subtle); padding-top:1rem;">
                <button type="button" class="btn btn-secondary" onclick="closeAddTariffModal()">Cancel</button>
                <button type="submit" class="btn btn-primary">Save Tariff</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

<script>
    function openAddTariffModal() {
        document.getElementById('addTariffModal').classList.add('active');
    }
    function closeAddTariffModal() {
        document.getElementById('addTariffModal').classList.remove('active');
    }
    function validateTariffForm(form) {
        const rate = parseFloat(form.ratePerKwh.value);
        if (isNaN(rate) || rate <= 0) {
            alert('Please enter a valid positive tariff rate.');
            return false;
        }
        return true;
    }
</script>
