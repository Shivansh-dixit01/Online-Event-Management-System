<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${event.title}" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<nav aria-label="breadcrumb" class="mb-3">
    <ol class="breadcrumb small">
        <li class="breadcrumb-item"><a href="${pageContext.request.contextPath}/events">Events</a></li>
        <li class="breadcrumb-item active" aria-current="page"><c:out value="${event.title}"/></li>
    </ol>
</nav>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card border-0 shadow-sm mb-4">
            <div class="card-body p-4">
                <div class="d-flex flex-wrap gap-2 mb-3">
                    <span class="badge bg-primary-subtle text-primary-emphasis"><c:out value="${event.category}"/></span>
                    <span class="badge bg-${event.status.badgeClass}"><c:out value="${event.status.label}"/></span>
                    <c:if test="${!event.registrationOpen}">
                        <span class="badge bg-danger">Registration Closed</span>
                    </c:if>
                </div>
                <h1 class="h3 fw-bold mb-3"><c:out value="${event.title}"/></h1>
                <p class="text-secondary mb-4" style="white-space: pre-line;"><c:out value="${event.description}"/></p>

                <div class="row g-3 bg-light rounded-3 p-3 small">
                    <div class="col-sm-6">
                        <div class="text-muted">Date &amp; Time</div>
                        <div class="fw-semibold">
                            <c:out value="${event.formattedEventDate}"/> &bull; <c:out value="${event.formattedStartTime}"/>
                            <c:if test="${event.endTime != null}"> - <c:out value="${event.formattedEndTime}"/></c:if>
                        </div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted">Registration Deadline</div>
                        <div class="fw-semibold"><c:out value="${event.formattedRegistrationDeadline}"/></div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted">Venue</div>
                        <div class="fw-semibold"><c:out value="${event.venue}"/>, <c:out value="${event.city}"/></div>
                    </div>
                    <div class="col-sm-6">
                        <div class="text-muted">Organizer &amp; Capacity</div>
                        <div class="fw-semibold"><c:out value="${event.organizerName}"/> &bull; <c:out value="${event.capacity}"/> capacity</div>
                    </div>
                </div>
            </div>
        </div>

        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">
                <i class="bi bi-ticket-detailed me-2 text-primary"></i>Ticket Tiers &amp; Waitlist
            </div>
            <div class="card-body">
                <c:choose>
                    <c:when test="${empty ticketTypes}">
                        <p class="text-muted mb-0">No ticket tiers have been configured for this event yet.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="vstack gap-3">
                            <c:forEach var="tier" items="${ticketTypes}">
                                <div class="border rounded-3 p-3">
                                    <div class="d-flex flex-column flex-md-row justify-content-between gap-3">
                                        <div>
                                            <div class="d-flex align-items-center gap-2 mb-1">
                                                <h3 class="h6 fw-bold mb-0"><c:out value="${tier.name}"/></h3>
                                                <c:choose>
                                                    <c:when test="${tier.soldOut}">
                                                        <span class="badge bg-warning text-dark">Sold Out</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="badge bg-success-subtle text-success-emphasis">
                                                            <c:out value="${tier.availableQuantity}"/> / <c:out value="${tier.totalQuantity}"/> available
                                                        </span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                            <p class="small text-muted mb-1"><c:out value="${tier.description}"/></p>
                                            <div class="fw-bold text-primary">
                                                <c:choose>
                                                    <c:when test="${tier.free}">Free Ticket (&#8377;0.00)</c:when>
                                                    <c:otherwise>&#8377;<fmt:formatNumber value="${tier.price}" minFractionDigits="2" maxFractionDigits="2"/></c:otherwise>
                                                </c:choose>
                                                <span class="text-muted fw-normal small ms-2">
                                                    (Max <c:out value="${tier.maxPerOrder}"/> per order)
                                                </span>
                                            </div>
                                        </div>

                                        <div class="d-flex align-items-center">
                                            <c:choose>
                                                <c:when test="${!event.registrationOpen || !tier.salesOpen}">
                                                    <span class="text-muted small">Sales Closed</span>
                                                </c:when>
                                                <c:when test="${sessionScope.currentUser == null}">
                                                    <a href="${pageContext.request.contextPath}/login?next=${pageContext.request.contextPath}/events/detail?id=${event.id}"
                                                       class="btn btn-outline-primary btn-sm">
                                                        Sign In as Attendee to Book
                                                    </a>
                                                </c:when>
                                                <c:when test="${sessionScope.currentUser.role != 'ATTENDEE'}">
                                                    <span class="badge bg-secondary-subtle text-secondary-emphasis">Attendee account required to book</span>
                                                </c:when>
                                                <c:when test="${!tier.soldOut}">
                                                    <form method="post" action="${pageContext.request.contextPath}/attendee/checkout"
                                                          class="d-flex align-items-center gap-2">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="eventId" value="${event.id}">
                                                        <input type="hidden" name="ticketTypeId" value="${tier.id}">
                                                        <label class="visually-hidden" for="qty-${tier.id}">Quantity</label>
                                                        <input type="number" id="qty-${tier.id}" name="quantity" value="1"
                                                               min="1" max="${tier.availableQuantity < tier.maxPerOrder ? tier.availableQuantity : tier.maxPerOrder}"
                                                               class="form-control form-control-sm" style="width: 72px;" required>
                                                        <button type="submit" class="btn btn-primary btn-sm text-nowrap">
                                                            Register &amp; Pay (Demo)
                                                        </button>
                                                    </form>
                                                </c:when>
                                                <c:otherwise>
                                                    <c:set var="alreadyWaiting" value="false"/>
                                                    <c:set var="myPos" value="0"/>
                                                    <c:forEach var="wl" items="${myWaitlists}">
                                                        <c:if test="${wl.ticketTypeId == tier.id && wl.status == 'WAITING'}">
                                                            <c:set var="alreadyWaiting" value="true"/>
                                                            <c:set var="myPos" value="${wl.queuePosition}"/>
                                                        </c:if>
                                                    </c:forEach>
                                                    <c:choose>
                                                        <c:when test="${alreadyWaiting}">
                                                            <span class="badge bg-info text-dark p-2">
                                                                <i class="bi bi-hourglass-split me-1"></i>Waitlisted (Position #<c:out value="${myPos}"/>)
                                                            </span>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <form method="post" action="${pageContext.request.contextPath}/attendee/waitlist/join"
                                                                  class="d-flex align-items-center gap-2">
                                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                                <input type="hidden" name="eventId" value="${event.id}">
                                                                <input type="hidden" name="ticketTypeId" value="${tier.id}">
                                                                <input type="number" name="requestedQuantity" value="1" min="1"
                                                                       max="${tier.maxPerOrder}" class="form-control form-control-sm" style="width: 72px;" required>
                                                                <button type="submit" class="btn btn-warning btn-sm fw-semibold text-dark text-nowrap">
                                                                    Join Waitlist
                                                                </button>
                                                            </form>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>

    <div class="col-lg-4">
        <div class="card border-0 shadow-sm mb-3">
            <div class="card-body">
                <h2 class="h6 fw-bold mb-2"><i class="bi bi-shield-check text-success me-1"></i>Demo Payment Notice</h2>
                <p class="small text-muted mb-0">
                    All ticket purchases use a simulated demo checkout flow. No real card numbers or billing data are collected.
                </p>
            </div>
        </div>
        <div class="card border-0 shadow-sm">
            <div class="card-body">
                <h2 class="h6 fw-bold mb-2"><i class="bi bi-hourglass-top text-warning me-1"></i>Smart Waitlist</h2>
                <p class="small text-muted mb-0">
                    If a ticket tier sells out, join the waitlist to reserve your place in queue. When another attendee cancels,
                    the next eligible entry is promoted automatically inside a database transaction.
                </p>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
