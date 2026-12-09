<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Home" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<section class="hero-panel p-4 p-md-5 mb-4 shadow-sm">
    <div class="row align-items-center g-4">
        <div class="col-lg-8">
            <span class="badge bg-warning text-dark mb-3 px-3 py-2">
                <i class="bi bi-lightning-charge-fill me-1"></i>Jakarta Servlets &bull; JSP/JSTL &bull; MySQL JDBC
            </span>
            <h1 class="display-6 fw-bold mb-3">Plan, Approve, and Attend Events in One Unified Platform</h1>
            <p class="lead opacity-75 mb-4">
                Organizers craft events and ticket tiers, Administrators govern approvals and live system health,
                and Attendees discover events, purchase demo tickets, and join smart waitlists.
            </p>
<<<<<<< HEAD
            <form method="get" action="${pageContext.request.contextPath}/events" class="mb-3" role="search">
                <div class="input-group" style="max-width: 520px;">
                    <span class="input-group-text bg-white border-0 text-muted">
                        <i class="bi bi-search"></i>
                    </span>
                    <input type="search" name="q" class="form-control border-0 shadow-none"
                           placeholder="Search events by title, venue, or topic..."
                           aria-label="Search events">
                    <button type="submit" class="btn btn-warning text-dark fw-semibold px-3">
                        Find Events
                    </button>
                </div>
            </form>
=======
>>>>>>> 84f5d6b6c3375901e3bef298e94fd7587a3455e1
            <div class="d-flex flex-wrap gap-2">
                <a href="${pageContext.request.contextPath}/events" class="btn btn-warning text-dark fw-semibold px-4">
                    <i class="bi bi-search me-1"></i>Explore Approved Events
                </a>
                <c:choose>
                    <c:when test="${sessionScope.currentUser == null}">
                        <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-light px-4">
                            Create Attendee Account
                        </a>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-light text-dark px-4">
                            Sign In
                        </a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}${sessionScope.currentUser.role.dashboardPath}"
                           class="btn btn-light text-dark fw-semibold px-4">
                            Go to My Dashboard
                        </a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
        <div class="col-lg-4">
<<<<<<< HEAD
            <div class="hero-snapshot p-3 p-md-4">
=======
            <div class="bg-white bg-opacity-10 rounded-4 p-3 p-md-4 border border-white border-opacity-25">
>>>>>>> 84f5d6b6c3375901e3bef298e94fd7587a3455e1
                <div class="small text-uppercase tracking-wide opacity-75 mb-3">Live Platform Snapshot</div>
                <div class="row g-3 text-center">
                    <div class="col-6">
                        <div class="fs-3 fw-bold"><c:out value="${stats.approvedEvents}"/></div>
                        <div class="small opacity-75">Live Events</div>
                    </div>
                    <div class="col-6">
                        <div class="fs-3 fw-bold"><c:out value="${stats.totalTicketsSold}"/></div>
                        <div class="small opacity-75">Tickets Issued</div>
                    </div>
                    <div class="col-6">
                        <div class="fs-3 fw-bold"><c:out value="${stats.totalRegistrations}"/></div>
                        <div class="small opacity-75">Registrations</div>
                    </div>
                    <div class="col-6">
                        <div class="fs-3 fw-bold"><c:out value="${stats.activeWaitlistCount}"/></div>
                        <div class="small opacity-75">Active Waitlist</div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<section class="mb-4">
    <div class="d-flex justify-content-between align-items-center mb-3">
        <div>
            <h2 class="h4 fw-bold mb-0">Featured Upcoming Events</h2>
            <p class="text-muted small mb-0">Admin-approved events currently open for browsing and registration</p>
        </div>
        <a href="${pageContext.request.contextPath}/events" class="btn btn-outline-primary btn-sm">
            View All Events <i class="bi bi-arrow-right ms-1"></i>
        </a>
    </div>

    <c:choose>
        <c:when test="${empty featuredEvents}">
            <div class="card border-0 shadow-sm p-4 text-center text-muted">
                No approved events are currently scheduled. Check back soon!
            </div>
        </c:when>
        <c:otherwise>
            <div class="row g-4">
                <c:forEach var="ev" items="${featuredEvents}">
                    <div class="col-md-6 col-lg-4">
                        <div class="card event-card h-100 shadow-sm">
                            <div class="card-body d-flex flex-column">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="badge bg-primary-subtle text-primary-emphasis"><c:out value="${ev.category}"/></span>
                                    <c:choose>
                                        <c:when test="${ev.totalTicketsAvailable > 0}">
                                            <span class="badge bg-success-subtle text-success-emphasis">
                                                <c:out value="${ev.totalTicketsAvailable}"/> left
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-warning-subtle text-warning-emphasis">Sold Out &bull; Waitlist</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <h3 class="h5 fw-bold mb-2">
                                    <a href="${pageContext.request.contextPath}/events/detail?id=${ev.id}"
                                       class="text-decoration-none text-dark stretched-link">
                                        <c:out value="${ev.title}"/>
                                    </a>
                                </h3>
                                <div class="small text-muted mb-2">
                                    <div><i class="bi bi-calendar-event me-1"></i><c:out value="${ev.formattedEventDate}"/> &bull; <c:out value="${ev.formattedStartTime}"/></div>
                                    <div><i class="bi bi-geo-alt me-1"></i><c:out value="${ev.venue}"/>, <c:out value="${ev.city}"/></div>
                                </div>
                                <p class="small text-secondary flex-grow-1 mb-3">
                                    <c:out value="${ev.description.length() > 110 ? ev.description.substring(0, 110).concat('...') : ev.description}"/>
                                </p>
                                <div class="d-flex justify-content-between align-items-center pt-2 border-top">
                                    <span class="fw-semibold text-primary">
                                        <c:choose>
                                            <c:when test="${ev.minTicketPrice == 0}">Free / From &#8377;0</c:when>
                                            <c:otherwise>From &#8377;<fmt:formatNumber value="${ev.minTicketPrice}" minFractionDigits="2" maxFractionDigits="2"/></c:otherwise>
                                        </c:choose>
                                    </span>
                                    <span class="small text-muted">Details &rarr;</span>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="row g-3 mt-2">
    <div class="col-md-4">
        <div class="card stat-card h-100 p-3 bg-white">
            <h3 class="h6 fw-bold text-primary"><i class="bi bi-shield-check me-2"></i>Administrator Governance</h3>
            <p class="small text-muted mb-0">Role management, event approval decisions, live polling activity feed, and configurable platform rules.</p>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card stat-card h-100 p-3 bg-white">
            <h3 class="h6 fw-bold text-primary"><i class="bi bi-kanban me-2"></i>Organizer Studio</h3>
            <p class="small text-muted mb-0">Create events, define tiered ticket pricing, broadcast announcements, and inspect privacy-safe aggregate demographics.</p>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card stat-card h-100 p-3 bg-white">
            <h3 class="h6 fw-bold text-primary"><i class="bi bi-ticket-perforated me-2"></i>Attendee Hub &amp; Waitlist</h3>
            <p class="small text-muted mb-0">Browse approved events, complete simulated demo checkout, receive notifications, and auto-promote from waitlists on cancellations.</p>
        </div>
    </div>
</section>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
