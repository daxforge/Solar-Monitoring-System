<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Hardware Maintenance Center" scope="request"/>
<c:set var="activeNav" value="maintenance" scope="request"/>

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
                        Hardware Maintenance Center
                    </h1>
                    <p style="color:var(--text-muted); font-size:0.9rem;">
                        Track hardware repairs, field dispatch tickets, device health ratings, and equipment service history.
                    </p>
                </div>

                <div>
                    <button type="button" class="btn btn-primary" onclick="openNewTicketModal()">
                        + Log Maintenance Ticket
                    </button>
                </div>
            </div>

            <!-- Status KPI Cards -->
            <div class="grid-3" style="margin-bottom:1.5rem;">
                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Active / Open Issues</span>
                        <div class="kpi-icon" style="background:var(--solar-rose-light); color:var(--solar-rose);">
                            <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"></circle><line x1="12" y1="8" x2="12" y2="12"></line><line x1="12" y1="16" x2="12.01" y2="16"></line></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${openTicketCount}"/></span>
                        <span class="kpi-unit">Tickets</span>
                    </div>
                    <div><span class="kpi-trend trend-down">Requires Field Attention</span></div>
                </div>

                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Hardware Fleet Size</span>
                        <div class="kpi-icon" style="background:var(--solar-sky-light); color:var(--solar-sky);">
                            <svg viewBox="0 0 24 24"><rect x="2" y="2" width="20" height="8" rx="2"></rect><rect x="2" y="14" width="20" height="8" rx="2"></rect></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${devices.size()}"/></span>
                        <span class="kpi-unit">Devices</span>
                    </div>
                    <div><span class="kpi-trend trend-neutral">Inverters, Panels, Batteries &amp; Meters</span></div>
                </div>

                <div class="card kpi-card">
                    <div class="kpi-top">
                        <span class="kpi-label">Service History Records</span>
                        <div class="kpi-icon" style="background:var(--solar-emerald-light); color:var(--solar-emerald);">
                            <svg viewBox="0 0 24 24"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
                        </div>
                    </div>
                    <div class="kpi-value-row">
                        <span class="kpi-number"><c:out value="${tickets.size()}"/></span>
                        <span class="kpi-unit">Logged</span>
                    </div>
                    <div><span class="kpi-trend trend-up">Documented Lifecycle Events</span></div>
                </div>
            </div>

            <!-- Filter Toolbar -->
            <div class="card" style="margin-bottom:1.5rem; padding:0.75rem 1.25rem;">
                <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem;">
                    <div style="display:flex; gap:0.5rem; align-items:center;">
                        <span style="font-size:0.85rem; font-weight:600; color:var(--text-muted); margin-right:0.5rem;">Status Filter:</span>
                        <a href="${pageContext.request.contextPath}/admin/maintenance?status=ALL"
                           class="btn btn-sm ${currentStatus == 'ALL' ? 'btn-primary' : 'btn-secondary'}">
                            All (<c:out value="${tickets.size()}"/>)
                        </a>
                        <a href="${pageContext.request.contextPath}/admin/maintenance?status=OPEN"
                           class="btn btn-sm ${currentStatus == 'OPEN' ? 'btn-primary' : 'btn-secondary'}">
                            Open
                        </a>
                        <a href="${pageContext.request.contextPath}/admin/maintenance?status=IN_PROGRESS"
                           class="btn btn-sm ${currentStatus == 'IN_PROGRESS' ? 'btn-primary' : 'btn-secondary'}">
                            In Progress
                        </a>
                        <a href="${pageContext.request.contextPath}/admin/maintenance?status=RESOLVED"
                           class="btn btn-sm ${currentStatus == 'RESOLVED' ? 'btn-primary' : 'btn-secondary'}">
                            Resolved
                        </a>
                    </div>
                </div>
            </div>

            <!-- Maintenance Tickets Table -->
            <div class="card table-card">
                <div class="table-toolbar">
                    <h3 style="font-size:1rem; font-weight:600;">Maintenance &amp; Repair Work Orders</h3>
                </div>

                <div class="table-responsive">
                    <table class="custom-table">
                        <thead>
                            <tr>
                                <th>Ticket Code</th>
                                <th>Target Device</th>
                                <th>Issue Title &amp; Scope</th>
                                <th>Severity</th>
                                <th>Assignee</th>
                                <th>Status</th>
                                <th style="text-align:right;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:choose>
                                <c:when test="${not empty tickets}">
                                    <c:forEach var="t" items="${tickets}">
                                        <tr>
                                            <td style="font-weight:700;"><code><c:out value="${t.ticketCode}"/></code></td>
                                            <td>
                                                <div>
                                                    <a href="${pageContext.request.contextPath}/admin/devices/detail?id=${t.deviceId}" style="font-weight:600; color:var(--solar-sky);">
                                                        <c:out value="${t.deviceCode}"/>
                                                    </a>
                                                    <div style="font-size:0.75rem; color:var(--text-muted);"><c:out value="${t.deviceName}"/></div>
                                                </div>
                                            </td>
                                            <td>
                                                <div style="font-weight:600; color:var(--text-main);"><c:out value="${t.title}"/></div>
                                                <div style="font-size:0.8rem; color:var(--text-secondary); max-width:320px; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">
                                                    <c:out value="${t.description}"/>
                                                </div>
                                            </td>
                                            <td><span class="severity-badge ${t.severity.badgeClass}"><c:out value="${t.severity.label}"/></span></td>
                                            <td><c:out value="${t.assignedTo}"/></td>
                                            <td>
                                                <form action="${pageContext.request.contextPath}/admin/maintenance" method="post" style="display:inline;">
                                                    <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                    <input type="hidden" name="action" value="updateStatus">
                                                    <input type="hidden" name="id" value="${t.id}">
                                                    <select name="status" onchange="this.form.submit()" style="font-size:0.8rem; padding:0.25rem 0.5rem; width:auto;">
                                                        <option value="OPEN" ${t.status.name() == 'OPEN' ? 'selected' : ''}>Open</option>
                                                        <option value="IN_PROGRESS" ${t.status.name() == 'IN_PROGRESS' ? 'selected' : ''}>In Progress</option>
                                                        <option value="RESOLVED" ${t.status.name() == 'RESOLVED' ? 'selected' : ''}>Resolved</option>
                                                        <option value="CLOSED" ${t.status.name() == 'CLOSED' ? 'selected' : ''}>Closed</option>
                                                    </select>
                                                </form>
                                            </td>
                                            <td style="text-align:right;">
                                                <a href="${pageContext.request.contextPath}/admin/devices/detail?id=${t.deviceId}" class="btn btn-secondary btn-sm">
                                                    Inspect
                                                </a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <tr>
                                        <td colspan="7" style="text-align:center; padding:2rem; color:var(--text-muted);">
                                            No maintenance tickets match the selected status filter.
                                        </td>
                                    </tr>
                                </c:otherwise>
                            </c:choose>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>

<!-- Modal: Log Maintenance Ticket -->
<div id="newTicketModal" class="modal-overlay">
    <div class="modal-box">
        <div style="padding:1.25rem 1.5rem; border-bottom:1px solid var(--border-subtle); display:flex; justify-content:space-between; align-items:center;">
            <h3 style="font-size:1.1rem; font-weight:700;">Log Maintenance Ticket</h3>
            <button type="button" class="icon-btn" onclick="closeNewTicketModal()">&times;</button>
        </div>

        <form action="${pageContext.request.contextPath}/admin/maintenance" method="post" style="padding:1.5rem;" onsubmit="return validateTicketForm(this)">
            <input type="hidden" name="csrfToken" value="${csrfToken}">
            <input type="hidden" name="action" value="create">

            <div style="display:grid; grid-template-columns:1fr 1fr; gap:1rem; margin-bottom:1rem;">
                <div>
                    <label for="ticketCode">Ticket Code</label>
                    <input type="text" id="ticketCode" name="ticketCode" placeholder="TCK-2026-004" required minlength="3">
                </div>
                <div>
                    <label for="deviceId">Target Hardware Device</label>
                    <select id="deviceId" name="deviceId" required>
                        <option value="">-- Select Device --</option>
                        <c:forEach var="d" items="${devices}">
                            <option value="${d.id}"><c:out value="${d.deviceCode}"/> &ndash; <c:out value="${d.name}"/></option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div style="margin-bottom:1rem;">
                <label for="ticketTitle">Issue Title</label>
                <input type="text" id="ticketTitle" name="title" placeholder="e.g. Inverter Ground Fault / String Degradation" required minlength="4">
            </div>

            <div style="display:grid; grid-template-columns:1fr 1fr; gap:1rem; margin-bottom:1rem;">
                <div>
                    <label for="ticketSeverity">Severity Grading</label>
                    <select id="ticketSeverity" name="severity" required>
                        <option value="LOW">Low (Routine Check)</option>
                        <option value="MEDIUM" selected>Medium (Standard Maintenance)</option>
                        <option value="HIGH">High (Performance Impairment)</option>
                        <option value="CRITICAL">Critical (Hardware Offline / Safety)</option>
                    </select>
                </div>
                <div>
                    <label for="assignedTo">Field Engineer / Technician</label>
                    <input type="text" id="assignedTo" name="assignedTo" placeholder="e.g. Marcus Vance" required>
                </div>
            </div>

            <div style="margin-bottom:1.5rem;">
                <label for="ticketDescription">Diagnostic Notes &amp; Troubleshooting Description</label>
                <textarea id="ticketDescription" name="description" rows="3" placeholder="Provide context regarding the observed fault, alert triggers, or maintenance instructions..." required></textarea>
            </div>

            <div style="display:flex; justify-content:flex-end; gap:0.75rem; border-top:1px solid var(--border-subtle); padding-top:1rem;">
                <button type="button" class="btn btn-secondary" onclick="closeNewTicketModal()">Cancel</button>
                <button type="submit" class="btn btn-primary">Create Work Order</button>
            </div>
        </form>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>

<script>
    function openNewTicketModal() {
        document.getElementById('newTicketModal').classList.add('active');
    }
    function closeNewTicketModal() {
        document.getElementById('newTicketModal').classList.remove('active');
    }
    function validateTicketForm(form) {
        if (!form.deviceId.value) {
            alert('Please select a target hardware device.');
            return false;
        }
        return true;
    }
</script>
