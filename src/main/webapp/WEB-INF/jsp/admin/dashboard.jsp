<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Admin Dashboard" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">Administrator Dashboard</h1>
        <p class="text-muted small mb-0">Platform governance, event approvals, sales metrics, and live system telemetry</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/admin/events?status=PENDING_APPROVAL" class="btn btn-warning btn-sm fw-semibold">
            Review Pending (<c:out value="${stats.pendingApprovals}"/>)
        </a>
        <a href="${pageContext.request.contextPath}/admin/activity" class="btn btn-outline-primary btn-sm">
            Live Activity Feed
        </a>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-6 col-lg-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Users (Active / Total)</div>
            <div class="fs-4 fw-bold"><c:out value="${stats.activeUsers}"/> / <c:out value="${stats.totalUsers}"/></div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Events (Approved / Total)</div>
            <div class="fs-4 fw-bold text-success"><c:out value="${stats.approvedEvents}"/> / <c:out value="${stats.totalEvents}"/></div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Registrations / Tickets Sold</div>
            <div class="fs-4 fw-bold text-primary"><c:out value="${stats.totalRegistrations}"/> / <c:out value="${stats.totalTicketsSold}"/></div>
        </div>
    </div>
    <div class="col-6 col-lg-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Demo Ticket Revenue</div>
            <div class="fs-4 fw-bold">&#8377;<fmt:formatNumber value="${stats.totalDemoRevenue}" minFractionDigits="2" maxFractionDigits="2"/></div>
        </div>
    </div>
</div>

<div class="row g-4 mb-4">
    <div class="col-lg-5">
        <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold py-3">Events by Lifecycle Status</div>
            <div class="card-body">
                <div class="chart-container">
                    <canvas id="adminStatusChart"></canvas>
                </div>
            </div>
        </div>
    </div>
    <div class="col-lg-7">
        <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold py-3">Ticket Sales by Event</div>
            <div class="card-body">
                <div class="chart-container">
                    <canvas id="adminSalesChart"></canvas>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
                <span class="fw-bold">Event Registrations &amp; Demo Revenue Summary</span>
                <a href="${pageContext.request.contextPath}/admin/events" class="small text-decoration-none">Manage All</a>
            </div>
            <div class="table-responsive">
                <table class="table table-hover mb-0 small">
                    <thead class="table-light">
                    <tr>
                        <th>Event</th>
                        <th>Organizer</th>
                        <th>Status</th>
                        <th class="text-end">Regs</th>
                        <th class="text-end">Tickets</th>
                        <th class="text-end">Demo Rev (&#8377;)</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="row" items="${eventSummaries}">
                        <tr>
                            <td class="fw-medium"><c:out value="${row.eventTitle}"/></td>
                            <td><c:out value="${row.organizerName}"/></td>
                            <td><span class="badge bg-${row.status.badgeClass}"><c:out value="${row.status.label}"/></span></td>
                            <td class="text-end"><c:out value="${row.confirmedRegistrations}"/></td>
                            <td class="text-end"><c:out value="${row.ticketsSold}"/></td>
                            <td class="text-end"><fmt:formatNumber value="${row.demoRevenue}" minFractionDigits="2" maxFractionDigits="2"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
                <span class="fw-bold">Recent System Activity</span>
                <a href="${pageContext.request.contextPath}/admin/activity" class="small text-decoration-none">Live View &rarr;</a>
            </div>
            <div class="list-group list-group-flush small">
                <c:forEach var="act" items="${recentActivities}">
                    <div class="list-group-item">
                        <div class="d-flex justify-content-between">
                            <span class="badge bg-secondary-subtle text-secondary-emphasis"><c:out value="${act.activityType}"/></span>
                            <span class="text-muted"><c:out value="${act.formattedCreatedAt}"/></span>
                        </div>
                        <div class="mt-1"><c:out value="${act.summary}"/></div>
                        <div class="text-muted">By <c:out value="${act.actorName}"/> (<c:out value="${act.actorRole}"/>)</div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>

<script>
window.addEventListener('DOMContentLoaded', () => {
    const statusLabels = ${statusLabelsJson};
    const statusCounts = ${statusCountsJson};
    const salesLabels = ${salesLabelsJson};
    const salesCounts = ${salesCountsJson};

    new Chart(document.getElementById('adminStatusChart'), {
        type: 'doughnut',
        data: {
            labels: statusLabels,
            datasets: [{
                data: statusCounts,
                backgroundColor: ['#64748b', '#f59e0b', '#10b981', '#ef4444', '#1e293b']
            }]
        },
        options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }
    });

    new Chart(document.getElementById('adminSalesChart'), {
        type: 'bar',
        data: {
            labels: salesLabels,
            datasets: [{
                label: 'Active Tickets Sold',
                data: salesCounts,
                backgroundColor: '#4f46e5',
                borderRadius: 6
            }]
        },
        options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: { y: { beginAtZero: true, ticks: { precision: 0 } } },
            plugins: { legend: { display: false } }
        }
    });
});
</script>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
