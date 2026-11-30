<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Smart Energy Planner" scope="request"/>
<c:set var="activeNav" value="planner" scope="request"/>

<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="app-container">
    <jsp:include page="/WEB-INF/views/common/sidebar.jsp"/>

    <main class="main-wrapper">
        <jsp:include page="/WEB-INF/views/common/topbar.jsp"/>
        <jsp:include page="/WEB-INF/views/common/toast.jsp"/>

        <div class="content-body fade-in">
            <!-- Header Banner -->
            <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:1.75rem; flex-wrap:wrap; gap:1rem;">
                <div>
                    <h1 style="font-size:1.6rem; font-weight:700; color:var(--text-main); margin-bottom:0.25rem;">
                        Smart Energy Planner
                    </h1>
                    <p style="color:var(--text-muted); font-size:0.9rem;">
                        Explainable rule-based intelligence optimizing your solar generation, household loads, and battery storage.
                    </p>
                </div>

                <div style="display:flex; gap:0.75rem; align-items:center;">
                    <form action="${pageContext.request.contextPath}/homeowner/recommendations" method="post" style="display:inline;">
                        <input type="hidden" name="csrfToken" value="${csrfToken}">
                        <input type="hidden" name="action" value="dismissAll">
                        <button type="submit" class="btn btn-secondary btn-sm" onclick="return confirm('Dismiss all active recommendations?');">
                            Dismiss All
                        </button>
                    </form>
                    <a href="${pageContext.request.contextPath}/homeowner/dashboard" class="btn btn-secondary btn-sm">
                        &larr; Back to Console
                    </a>
                </div>
            </div>

            <!-- Active Grid Tariff Context Banner -->
            <div class="card" style="margin-bottom:1.5rem; background:var(--bg-surface-subtle); border-left: 3px solid var(--solar-amber);">
                <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem;">
                    <div style="display:flex; align-items:center; gap:1rem;">
                        <div class="kpi-icon" style="background:var(--solar-sky-light); color:var(--solar-sky); width:46px; height:46px;">
                            <svg viewBox="0 0 24 24"><polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline></svg>
                        </div>
                        <div>
                            <div style="font-size:0.8rem; text-transform:uppercase; letter-spacing:0.05em; color:var(--text-muted);">Current Grid Rate Tier</div>
                            <div style="display:flex; align-items:center; gap:0.6rem; margin-top:0.2rem;">
                                <span style="font-size:1.25rem; font-weight:700; color:var(--text-main);"><c:out value="${activeTariff.name}"/></span>
                                <span class="status-chip ${activeTariff.category.cssClass}"><c:out value="${activeTariff.category.displayName}"/></span>
                                <span style="font-weight:700; font-size:1rem; color:var(--solar-amber);">$<c:out value="${activeTariff.ratePerKwh}"/> / kWh</span>
                            </div>
                        </div>
                    </div>

                    <c:if test="${upcomingTariff != null}">
                        <div style="font-size:0.85rem; background:var(--bg-surface); padding:0.6rem 1rem; border-radius:var(--radius-md); border:1px solid var(--border-subtle);">
                            <span style="color:var(--text-muted);">Upcoming Window:</span>
                            <strong style="color:var(--solar-coral); margin-left:0.35rem;"><c:out value="${upcomingTariff.name}"/> ($<c:out value="${upcomingTariff.ratePerKwh}"/>/kWh)</strong>
                            <span style="color:var(--text-muted);"> starts at <c:out value="${upcomingTariff.startTime}"/></span>
                        </div>
                    </c:if>
                </div>
            </div>

            <!-- Filter Toolbar -->
            <div class="card" style="margin-bottom:1.5rem; padding:0.75rem 1.25rem;">
                <div style="display:flex; justify-content:space-between; align-items:center; flex-wrap:wrap; gap:1rem;">
                    <div style="display:flex; gap:0.5rem; align-items:center;">
                        <span style="font-size:0.85rem; font-weight:600; color:var(--text-muted); margin-right:0.5rem;">Filter:</span>
                        <a href="${pageContext.request.contextPath}/homeowner/recommendations?filter=ALL"
                           class="btn btn-sm ${currentFilter == 'ALL' ? 'btn-primary' : 'btn-secondary'}">
                            All (<c:out value="${recommendations.size()}"/>)
                        </a>
                        <a href="${pageContext.request.contextPath}/homeowner/recommendations?filter=NEW"
                           class="btn btn-sm ${currentFilter == 'NEW' ? 'btn-primary' : 'btn-secondary'}">
                            New
                        </a>
                        <a href="${pageContext.request.contextPath}/homeowner/recommendations?filter=VIEWED"
                           class="btn btn-sm ${currentFilter == 'VIEWED' ? 'btn-primary' : 'btn-secondary'}">
                            Viewed
                        </a>
                        <a href="${pageContext.request.contextPath}/homeowner/recommendations?filter=DISMISSED"
                           class="btn btn-sm ${currentFilter == 'DISMISSED' ? 'btn-primary' : 'btn-secondary'}">
                            Dismissed
                        </a>
                    </div>
                    <div style="font-size:0.8rem; color:var(--text-muted);">
                        Recommendations auto-refresh based on real-time solar harvest &amp; tariff conditions
                    </div>
                </div>
            </div>

            <!-- Recommendations List -->
            <div style="display:flex; flex-direction:column; gap:1.25rem;">
                <c:choose>
                    <c:when test="${not empty recommendations}">
                        <c:forEach var="rec" items="${recommendations}">
                            <div class="recommendation-card priority-${rec.priority.name().toLowerCase()}">
                                <div class="rec-header-row">
                                    <div class="rec-title-group">
                                        <span class="severity-badge ${rec.priority.badgeClass}"><c:out value="${rec.priority.displayName}"/></span>
                                        <span style="font-size:1.05rem; font-weight:700; color:var(--text-main);"><c:out value="${rec.title}"/></span>
                                        <c:if test="${rec.status.name() == 'NEW'}">
                                            <span class="status-chip chip-status-open" style="font-size:0.7rem; padding:0.15rem 0.5rem;">NEW</span>
                                        </c:if>
                                    </div>

                                    <div style="display:flex; align-items:center; gap:0.75rem;">
                                        <c:if test="${rec.estimatedSaving > 0}">
                                            <div class="rec-savings-badge" title="Estimated savings from taking action">
                                                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M12 2v20M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
                                                <span>Est. Save ~$ <c:out value="${rec.estimatedSaving}"/></span>
                                            </div>
                                        </c:if>

                                        <c:if test="${rec.status.name() != 'DISMISSED'}">
                                            <form action="${pageContext.request.contextPath}/homeowner/recommendations" method="post" style="display:inline;">
                                                <input type="hidden" name="csrfToken" value="${csrfToken}">
                                                <input type="hidden" name="action" value="dismiss">
                                                <input type="hidden" name="id" value="${rec.id}">
                                                <button type="submit" class="icon-btn" title="Dismiss Recommendation" style="color:var(--text-muted);">
                                                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
                                                </button>
                                            </form>
                                        </c:if>
                                    </div>
                                </div>

                                <div class="rec-reason">
                                    <strong style="color:var(--text-main);">Why this recommendation:</strong>
                                    <c:out value="${rec.reason}"/>
                                </div>

                                <div style="display:flex; justify-content:space-between; align-items:center; border-top:1px solid var(--border-subtle); padding-top:0.75rem; font-size:0.78rem; color:var(--text-muted);">
                                    <span>Triggered: <c:out value="${rec.createdAt}"/></span>
                                    <span>Rule ID: <code><c:out value="${rec.ruleKey}"/></code> &bull; Status: <strong style="text-transform:uppercase;"><c:out value="${rec.status.label}"/></strong></span>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="card" style="text-align:center; padding:3.5rem 1rem; color:var(--text-muted);">
                            <div style="font-size:2.5rem; margin-bottom:1rem;">☀️</div>
                            <h3 style="color:var(--text-main); margin-bottom:0.5rem;">No Active Recommendations</h3>
                            <p style="max-width:480px; margin:0 auto; font-size:0.9rem;">
                                Your solar arrays, household consumption, and battery reserves are operating in optimal harmony for the current tariff schedule.
                            </p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
