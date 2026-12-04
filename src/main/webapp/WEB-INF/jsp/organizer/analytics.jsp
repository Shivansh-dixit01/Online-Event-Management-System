<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Event Analytics & Waitlist" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">Event Statistics, Demographics &amp; Waitlist</h1>
        <p class="text-muted small mb-0">Ticket sales, privacy-conscious aggregate demographics, and FIFO waitlist queue</p>
    </div>
    <form method="get" action="${pageContext.request.contextPath}/organizer/analytics">
        <select name="eventId" class="form-select form-select-sm" onchange="this.form.submit()">
            <c:forEach var="ev" items="${events}">
                <option value="${ev.id}" <c:if test="${selectedEvent != null && selectedEvent.id == ev.id}">selected</c:if>>
                    <c:out value="${ev.title}"/>
                </option>
            </c:forEach>
        </select>
    </form>
</div>

<c:if test="${selectedEvent != null && stats != null}">
    <div class="row g-3 mb-4">
        <div class="col-6 col-lg-3">
            <div class="card stat-card bg-white p-3">
                <div class="small text-muted">Confirmed Registrations</div>
                <div class="fs-4 fw-bold text-success"><c:out value="${stats.confirmedRegistrations}"/></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="card stat-card bg-white p-3">
                <div class="small text-muted">Tickets Sold / Capacity</div>
                <div class="fs-4 fw-bold text-primary"><c:out value="${stats.totalTicketsSold}"/> / <c:out value="${stats.totalCapacity}"/></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="card stat-card bg-white p-3">
                <div class="small text-muted">Demo Revenue</div>
                <div class="fs-4 fw-bold">&#8377;<fmt:formatNumber value="${stats.totalDemoRevenue}" minFractionDigits="2" maxFractionDigits="2"/></div>
            </div>
        </div>
        <div class="col-6 col-lg-3">
            <div class="card stat-card bg-white p-3">
                <div class="small text-muted">Active Waitlist Queue</div>
                <div class="fs-4 fw-bold text-warning"><c:out value="${stats.waitingCount}"/></div>
            </div>
        </div>
    </div>

    <div class="row g-4 mb-4">
        <div class="col-lg-4">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-white fw-bold py-3">Tickets Sold by Tier</div>
                <div class="card-body"><div class="chart-container"><canvas id="tierChart"></canvas></div></div>
            </div>
        </div>
        <div class="col-lg-4">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-white fw-bold py-3">
                    Aggregate City Distribution
                    <span class="badge bg-light text-muted fw-normal">Privacy-Safe</span>
                </div>
                <div class="card-body"><div class="chart-container"><canvas id="cityChart"></canvas></div></div>
            </div>
        </div>
        <div class="col-lg-4">
            <div class="card border-0 shadow-sm h-100">
                <div class="card-header bg-white fw-bold py-3">
                    Aggregate Age Bands
                    <span class="badge bg-light text-muted fw-normal">Privacy-Safe</span>
                </div>
                <div class="card-body"><div class="chart-container"><canvas id="ageChart"></canvas></div></div>
            </div>
        </div>
    </div>

    <div class="row g-4">
        <div class="col-lg-6">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-white fw-bold py-3">
                    <i class="bi bi-hourglass-split text-warning me-2"></i>Event Waitlist Queue
                </div>
                <c:choose>
                    <c:when test="${empty waitlistEntries}">
                        <div class="card-body text-muted small">No waitlist entries for this event yet.</div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0 small">
                                <thead class="table-light">
                                <tr>
                                    <th>Pos</th>
                                    <th>Attendee</th>
                                    <th>Tier</th>
                                    <th>Qty</th>
                                    <th>Status</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="w" items="${waitlistEntries}">
                                    <tr>
                                        <td class="fw-bold">
                                            <c:choose>
                                                <c:when test="${w.queuePosition > 0}">#<c:out value="${w.queuePosition}"/></c:when>
                                                <c:otherwise>-</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><c:out value="${w.attendeeName}"/></td>
                                        <td><c:out value="${w.ticketTypeName}"/></td>
                                        <td><c:out value="${w.requestedQuantity}"/></td>
                                        <td><span class="badge bg-${w.status.badgeClass}"><c:out value="${w.status.label}"/></span></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>

        <div class="col-lg-6">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-white fw-bold py-3">Registrations Roster</div>
                <c:choose>
                    <c:when test="${empty registrations}">
                        <div class="card-body text-muted small">No registrations recorded yet.</div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table table-hover mb-0 small">
                                <thead class="table-light">
                                <tr>
                                    <th>Code</th>
                                    <th>Attendee</th>
                                    <th>Status</th>
                                    <th>Registered</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="r" items="${registrations}">
                                    <tr>
                                        <td class="font-monospace"><c:out value="${r.registrationCode}"/></td>
                                        <td><c:out value="${r.attendeeName}"/></td>
                                        <td><span class="badge bg-${r.status.badgeClass}"><c:out value="${r.status.label}"/></span></td>
                                        <td class="text-muted"><c:out value="${r.formattedRegisteredAt}"/></td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <script>
    window.addEventListener('DOMContentLoaded', () => {
        const makeBar = (id, labels, data, color) => new Chart(document.getElementById(id), {
            type: 'bar',
            data: { labels, datasets: [{ data, backgroundColor: color, borderRadius: 6 }] },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
                plugins: { legend: { display: false } }
            }
        });
        makeBar('tierChart', ${tierLabelsJson}, ${tierCountsJson}, '#4f46e5');
        makeBar('cityChart', ${cityLabelsJson}, ${cityCountsJson}, '#0ea5e9');
        new Chart(document.getElementById('ageChart'), {
            type: 'doughnut',
            data: {
                labels: ${ageLabelsJson},
                datasets: [{ data: ${ageCountsJson}, backgroundColor: ['#64748b', '#4f46e5', '#10b981', '#f59e0b', '#0ea5e9', '#ec4899', '#8b5cf6'] }]
            },
            options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }
        });
    });
    </script>
</c:if>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
