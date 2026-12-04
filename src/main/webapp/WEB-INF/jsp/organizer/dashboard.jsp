<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Organizer Dashboard" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">Organizer Workspace</h1>
        <p class="text-muted small mb-0">Manage your events, ticket tiers, upcoming deadlines, and attendee updates</p>
    </div>
    <div class="d-flex gap-2">
        <a href="${pageContext.request.contextPath}/organizer/events" class="btn btn-primary btn-sm">
            <i class="bi bi-plus-circle me-1"></i>Create / Manage Events
        </a>
        <a href="${pageContext.request.contextPath}/organizer/announcements" class="btn btn-outline-primary btn-sm">
            Send Announcement
        </a>
    </div>
</div>

<div class="row g-3 mb-4">
    <div class="col-6 col-md-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Total My Events</div>
            <div class="fs-4 fw-bold"><c:out value="${events.size()}"/></div>
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Approved &amp; Live</div>
            <div class="fs-4 fw-bold text-success"><c:out value="${approvedCount}"/></div>
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Pending Approval</div>
            <div class="fs-4 fw-bold text-warning"><c:out value="${pendingCount}"/></div>
        </div>
    </div>
    <div class="col-6 col-md-3">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Tickets Sold</div>
            <div class="fs-4 fw-bold text-primary"><c:out value="${totalTicketsSold}"/></div>
        </div>
    </div>
</div>

<div class="card border-0 shadow-sm">
    <div class="card-header bg-white fw-bold py-3">
        <i class="bi bi-clock-history me-2 text-primary"></i>Upcoming Events &amp; Registration Deadlines
    </div>
    <c:choose>
        <c:when test="${empty upcomingEvents}">
            <div class="card-body text-center text-muted py-4">
                No upcoming events yet. <a href="${pageContext.request.contextPath}/organizer/events">Create your first event</a>.
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-hover mb-0 small">
                    <thead class="table-light">
                    <tr>
                        <th>Event</th>
                        <th>Event Date</th>
                        <th>Registration Deadline</th>
                        <th>Approval Status</th>
                        <th class="text-end">Sold / Avail</th>
                        <th class="text-end">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="ev" items="${upcomingEvents}">
                        <tr>
                            <td>
                                <div class="fw-semibold"><c:out value="${ev.title}"/></div>
                                <div class="text-muted"><c:out value="${ev.venue}"/>, <c:out value="${ev.city}"/></div>
                            </td>
                            <td><c:out value="${ev.formattedEventDate}"/> &bull; <c:out value="${ev.formattedStartTime}"/></td>
                            <td><c:out value="${ev.formattedRegistrationDeadline}"/></td>
                            <td><span class="badge bg-${ev.status.badgeClass}"><c:out value="${ev.status.label}"/></span></td>
                            <td class="text-end"><c:out value="${ev.totalTicketsSold}"/> / <c:out value="${ev.totalTicketsAvailable}"/></td>
                            <td class="text-end">
                                <div class="d-inline-flex gap-1">
                                    <a href="${pageContext.request.contextPath}/organizer/tickets?eventId=${ev.id}" class="btn btn-outline-primary btn-sm">Tickets</a>
                                    <a href="${pageContext.request.contextPath}/organizer/analytics?eventId=${ev.id}" class="btn btn-outline-secondary btn-sm">Analytics</a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
