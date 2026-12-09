<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Attendee Hub" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">Welcome, <c:out value="${sessionScope.currentUser.fullName}"/></h1>
        <p class="text-muted small mb-0">Your upcoming events, waitlist queue positions, and organizer announcements</p>
    </div>
    <a href="${pageContext.request.contextPath}/events" class="btn btn-primary btn-sm">
        <i class="bi bi-compass me-1"></i>Discover Events
    </a>
</div>

<div class="row g-3 mb-4">
    <div class="col-6 col-md-4">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Upcoming Active Passes</div>
            <div class="fs-4 fw-bold text-success"><c:out value="${upcomingTickets.size()}"/></div>
        </div>
    </div>
    <div class="col-6 col-md-4">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Total Ticket Orders</div>
            <div class="fs-4 fw-bold text-primary"><c:out value="${totalTicketOrders}"/></div>
        </div>
    </div>
    <div class="col-12 col-md-4">
        <div class="card stat-card bg-white p-3">
            <div class="small text-muted">Unread Notifications</div>
            <div class="fs-4 fw-bold text-warning"><c:out value="${unreadNotificationCount != null ? unreadNotificationCount : 0}"/></div>
        </div>
    </div>
</div>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="card border-0 shadow-sm mb-4">
            <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
                <span class="fw-bold">Upcoming Events</span>
                <a href="${pageContext.request.contextPath}/attendee/tickets" class="small text-decoration-none">All Tickets &rarr;</a>
            </div>
            <c:choose>
                <c:when test="${empty upcomingTickets}">
                    <div class="card-body text-muted small">
                        You have no upcoming active tickets yet. <a href="${pageContext.request.contextPath}/events">Browse events</a>!
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="list-group list-group-flush">
                        <c:forEach var="t" items="${upcomingTickets}">
                            <div class="list-group-item p-3">
                                <div class="d-flex justify-content-between align-items-start">
                                    <div>
                                        <h2 class="h6 fw-bold mb-1">
                                            <a href="${pageContext.request.contextPath}/events/detail?id=${t.eventId}" class="text-decoration-none">
                                                <c:out value="${t.eventTitle}"/>
                                            </a>
                                        </h2>
                                        <div class="small text-muted">
                                            <c:out value="${t.formattedEventDate}"/> &bull; <c:out value="${t.formattedStartTime}"/>
                                            &bull; <c:out value="${t.venue}"/>, <c:out value="${t.city}"/>
                                        </div>
                                        <div class="small mt-1">
                                            <span class="badge bg-primary-subtle text-primary-emphasis">
                                                <c:out value="${t.quantity}"/>x <c:out value="${t.ticketTypeName}"/>
                                            </span>
                                            <span class="font-monospace ms-2"><c:out value="${t.ticketCode}"/></span>
                                        </div>
                                    </div>
                                    <span class="badge bg-success">Confirmed</span>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>

        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">My Waitlist Positions</div>
            <c:choose>
                <c:when test="${empty waitlistEntries}">
                    <div class="card-body text-muted small">You are not currently on any event waitlist.</div>
                </c:when>
                <c:otherwise>
                    <div class="list-group list-group-flush small">
                        <c:forEach var="w" items="${waitlistEntries}">
                            <div class="list-group-item d-flex justify-content-between align-items-center">
                                <div>
                                    <div class="fw-semibold"><c:out value="${w.eventTitle}"/></div>
                                    <div class="text-muted"><c:out value="${w.ticketTypeName}"/> (Qty: <c:out value="${w.requestedQuantity}"/>)</div>
                                </div>
                                <div class="text-end">
                                    <span class="badge bg-${w.status.badgeClass}"><c:out value="${w.status.label}"/></span>
                                    <c:if test="${w.queuePosition > 0}">
                                        <div class="fw-bold text-primary mt-1">Queue #<c:out value="${w.queuePosition}"/></div>
                                    </c:if>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="col-lg-5">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
                <span class="fw-bold">Recent Notifications</span>
                <a href="${pageContext.request.contextPath}/attendee/notifications" class="small text-decoration-none">View All</a>
            </div>
            <c:choose>
                <c:when test="${empty recentNotifications}">
                    <div class="card-body text-muted small">No notifications yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="list-group list-group-flush small">
                        <c:forEach var="n" items="${recentNotifications}">
                            <div class="list-group-item ${!n.read ? 'bg-light' : ''}">
                                <div class="d-flex justify-content-between mb-1">
                                    <span class="badge bg-${n.category.badgeClass}"><c:out value="${n.category.label}"/></span>
                                    <span class="text-muted"><c:out value="${n.formattedCreatedAt}"/></span>
                                </div>
                                <div class="fw-semibold"><c:out value="${n.title}"/></div>
                                <div class="text-secondary"><c:out value="${n.message}"/></div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
