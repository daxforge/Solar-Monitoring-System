<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Hardware Diagnostic Inspection" scope="request"/>
<c:set var="activeNav" value="devices" scope="request"/>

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
                    <div style="display:flex; align-items:center; gap:0.75rem; margin-bottom:0.35rem;">
                        <h1 style="font-size:1.6rem; font-weight:700; color:var(--text-main); margin-bottom:0;">
                            <c:out value="${device.name}"/>
                        </h1>
                        <span class="status-chip ${device.status.cssClass}"><c:out value="${device.status.label}"/></span>
                    </div>
                    <p style="color:var(--text-muted); font-size:0.9rem;">
                        <code><c:out value="${device.deviceCode}"/></code> &bull; <c:out value="${device.type.displayName}"/> &bull; <c:out value="${device.location}"/>
                    </p>
                </div>

                <div style="display:flex; gap:0.75rem;">
                    <a href="${pageContext.request.contextPath}/admin/maintenance" class="btn btn-primary btn-sm">
                        + Maintenance Center
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/devices" class="btn btn-secondary btn-sm">
                        &larr; All Devices
                    </a>
                </div>
            </div>

            <!-- Health Score Diagnostics & Device Specs -->
            <div class="grid-2" style="margin-bottom:1.5rem;">
                <!-- Comprehensive Health Score Card -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <span>Hardware Health Index</span>
                        </div>
                        <span class="badge" style="background:${healthScore.ratingColor}; color:#fff; font-weight:700;">
                            <c:out value="${healthScore.ratingLabel}"/>
                        </span>
                    </div>

                    <div style="display:flex; align-items:center; gap:1.75rem; margin:1rem 0 1.5rem 0;">
                        <div style="width:96px; height:96px; border-radius:50%; border:6px solid ${healthScore.ratingColor}; display:flex; flex-direction:column; align-items:center; justify-content:center;">
                            <span style="font-size:1.6rem; font-weight:800; color:var(--text-main); line-height:1;"><c:out value="${healthScore.overallScore}"/>%</span>
                            <span style="font-size:0.7rem; color:var(--text-muted); text-transform:uppercase; margin-top:2px;">Health</span>
                        </div>

                        <div style="flex:1; display:flex; flex-direction:column; gap:0.6rem;">
                            <div>
                                <div style="display:flex; justify-content:space-between; font-size:0.8rem; margin-bottom:0.2rem;">
                                    <span>Operating Status</span>
                                    <strong><c:out value="${healthScore.statusScore}"/> / 40 pts</strong>
                                </div>
                                <div style="width:100%; height:6px; background:var(--bg-surface-subtle); border-radius:3px; overflow:hidden;">
                                    <div style="width:${(healthScore.statusScore / 40.0) * 100}%; height:100%; background:var(--solar-sky);"></div>
                                </div>
                            </div>

                            <div>
                                <div style="display:flex; justify-content:space-between; font-size:0.8rem; margin-bottom:0.2rem;">
                                    <span>Sensor Alert Index</span>
                                    <strong><c:out value="${healthScore.alertScore}"/> / 30 pts</strong>
                                </div>
                                <div style="width:100%; height:6px; background:var(--bg-surface-subtle); border-radius:3px; overflow:hidden;">
                                    <div style="width:${(healthScore.alertScore / 30.0) * 100}%; height:100%; background:var(--solar-emerald);"></div>
                                </div>
                            </div>

                            <div>
                                <div style="display:flex; justify-content:space-between; font-size:0.8rem; margin-bottom:0.2rem;">
                                    <span>Telemetry Stream Recency</span>
                                    <strong><c:out value="${healthScore.telemetryScore}"/> / 20 pts</strong>
                                </div>
                                <div style="width:100%; height:6px; background:var(--bg-surface-subtle); border-radius:3px; overflow:hidden;">
                                    <div style="width:${(healthScore.telemetryScore / 20.0) * 100}%; height:100%; background:var(--solar-amber);"></div>
                                </div>
                            </div>
                        </div>
                    </div>

                    <div style="border-top:1px solid var(--border-subtle); padding-top:0.75rem; font-size:0.85rem; color:var(--text-muted); display:flex; justify-content:space-between;">
                        <span>Active Sensor Alerts: <strong><c:out value="${healthScore.activeAlertCount}"/></strong></span>
                        <span>Last Telemetry: <strong><c:out value="${healthScore.lastSeenMinutesAgo}"/> mins ago</strong></span>
                    </div>
                </div>

                <!-- Hardware Specifications -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <span>Hardware Specifications</span>
                        </div>
                    </div>

                    <div style="display:flex; flex-direction:column; gap:0.85rem; margin-top:0.5rem;">
                        <div style="display:flex; justify-content:space-between; padding-bottom:0.6rem; border-bottom:1px solid var(--border-subtle); font-size:0.9rem;">
                            <span style="color:var(--text-muted);">Hardware Identifier</span>
                            <code><c:out value="${device.deviceCode}"/></code>
                        </div>
                        <div style="display:flex; justify-content:space-between; padding-bottom:0.6rem; border-bottom:1px solid var(--border-subtle); font-size:0.9rem;">
                            <span style="color:var(--text-muted);">Rated Capacity</span>
                            <strong><c:out value="${device.capacityKw}"/> kW</strong>
                        </div>
                        <div style="display:flex; justify-content:space-between; padding-bottom:0.6rem; border-bottom:1px solid var(--border-subtle); font-size:0.9rem;">
                            <span style="color:var(--text-muted);">Installation Location</span>
                            <span><c:out value="${device.location}"/></span>
                        </div>
                        <div style="display:flex; justify-content:space-between; padding-bottom:0.6rem; border-bottom:1px solid var(--border-subtle); font-size:0.9rem;">
                            <span style="color:var(--text-muted);">Commissioning Date</span>
                            <span><c:out value="${device.installedOn}"/></span>
                        </div>
                        <div style="display:flex; justify-content:space-between; font-size:0.9rem;">
                            <span style="color:var(--text-muted);">Registered Owner</span>
                            <span><c:out value="${device.ownerName != null ? device.ownerName : 'System Managed'}"/></span>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Maintenance Timeline & Recent Telemetry -->
            <div class="grid-2">
                <!-- Timeline -->
                <div class="card">
                    <div class="card-header">
                        <div class="card-title">
                            <span>Service &amp; Diagnostic Event Timeline</span>
                        </div>
                        <span class="badge" style="font-size:0.75rem; color:var(--text-muted);"><c:out value="${timeline.size()}"/> Events</span>
                    </div>

                    <c:choose>
                        <c:when test="${not empty timeline}">
                            <div class="timeline-wrap" style="margin-top:1rem;">
                                <c:forEach var="item" items="${timeline}">
                                    <div class="timeline-item">
                                        <div class="timeline-marker"></div>
                                        <div class="timeline-content">
                                            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:0.35rem;">
                                                <span style="font-weight:700; color:var(--text-main); font-size:0.92rem;"><c:out value="${item.title}"/></span>
                                                <span class="status-chip ${item.badgeClass}" style="font-size:0.7rem; padding:0.15rem 0.5rem;"><c:out value="${item.badge}"/></span>
                                            </div>
                                            <div style="font-size:0.83rem; color:var(--text-secondary); margin-bottom:0.5rem;">
                                                <c:out value="${item.description}"/>
                                            </div>
                                            <div style="font-size:0.75rem; color:var(--text-muted); display:flex; justify-content:space-between;">
                                                <span>Recorded: <c:out value="${item.date}"/></span>
                                                <span>By: <c:out value="${item.author}"/></span>
                                            </div>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div style="text-align:center; padding:2.5rem 1rem; color:var(--text-muted);">
                                No maintenance tickets or safety alerts logged for this device.
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Recent Readings Table -->
                <div class="card table-card">
                    <div class="table-toolbar">
                        <h3 style="font-size:1rem; font-weight:600;">Recent Stream Telemetry</h3>
                    </div>

                    <div class="table-responsive">
                        <table class="custom-table">
                            <thead>
                                <tr>
                                    <th>Timestamp</th>
                                    <th>Production</th>
                                    <th>Consumption</th>
                                    <th>Battery SoC</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:choose>
                                    <c:when test="${not empty recentReadings}">
                                        <c:forEach var="r" items="${recentReadings}">
                                            <tr>
                                                <td style="font-size:0.82rem;"><c:out value="${r.readingTime}"/></td>
                                                <td style="color:var(--solar-amber); font-weight:600;"><c:out value="${r.productionKw}"/> kW</td>
                                                <td><c:out value="${r.consumptionKw}"/> kW</td>
                                                <td><c:out value="${r.batteryPercent}"/>%</td>
                                            </tr>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <tr>
                                            <td colspan="4" style="text-align:center; padding:2rem; color:var(--text-muted);">
                                                No recent telemetry stream recorded for this unit.
                                            </td>
                                        </tr>
                                    </c:otherwise>
                                </c:choose>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
