<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="My Tickets & Waitlist" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<h1 class="h3 fw-bold mb-1">My Tickets, Registrations &amp; Waitlists</h1>
<p class="text-muted small mb-4">View your ticket passes, demo payment receipts, cancellations, and waitlist queue status</p>

<div class="card border-0 shadow-sm mb-4">
    <div class="card-header bg-white fw-bold py-3">
        <i class="bi bi-ticket-perforated me-2 text-primary"></i>Ticket Purchases &amp; Passes
    </div>
    <c:choose>
        <c:when test="${empty tickets}">
            <div class="card-body text-center text-muted py-4">
                No tickets purchased yet. <a href="${pageContext.request.contextPath}/events">Browse approved events</a>.
            </div>
        </c:when>
        <c:otherwise>
            <div class="card-body vstack gap-3">
                <c:forEach var="t" items="${tickets}">
                    <div class="ticket-pass-box p-3">
                        <div class="row align-items-center g-3">
                            <div class="col-md-8">
                                <div class="d-flex flex-wrap align-items-center gap-2 mb-1">
                                    <span class="badge bg-${t.purchaseStatus == 'ACTIVE' ? 'success' : 'secondary'}">
                                        <c:out value="${t.purchaseStatus}"/>
                                    </span>
                                    <span class="badge bg-${t.paymentStatus.badgeClass}">
                                        <c:out value="${t.paymentStatus.label}"/>
                                    </span>
                                    <span class="font-monospace small fw-bold text-primary"><c:out value="${t.ticketCode}"/></span>
                                </div>
                                <h2 class="h6 fw-bold mb-1"><c:out value="${t.eventTitle}"/></h2>
                                <div class="small text-muted">
                                    <c:out value="${t.formattedEventDate}"/> at <c:out value="${t.formattedStartTime}"/>
                                    &bull; <c:out value="${t.venue}"/>, <c:out value="${t.city}"/>
                                </div>
                                <div class="small mt-1">
                                    <strong><c:out value="${t.quantity}"/>x <c:out value="${t.ticketTypeName}"/></strong>
                                    &bull; Total: &#8377;<fmt:formatNumber value="${t.totalAmount}" minFractionDigits="2" maxFractionDigits="2"/>
                                    &bull; Demo Ref: <span class="font-monospace"><c:out value="${t.demoReference}"/></span>
                                </div>
                            </div>
                            <div class="col-md-4 text-md-end">
                                <c:if test="${t.cancellable}">
                                    <form method="post" action="${pageContext.request.contextPath}/attendee/tickets/cancel" class="m-0">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="purchaseId" value="${t.purchaseId}">
                                        <button type="submit" class="btn btn-outline-danger btn-sm"
                                                data-confirm="Cancel this ticket? Inventory will be restored and any waitlisted attendee will be promoted automatically.">
                                            Cancel Ticket (Demo Refund)
                                        </button>
                                    </form>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<div class="row g-4">
    <div class="col-lg-6">
        <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold py-3">Waitlist Entries</div>
            <c:choose>
                <c:when test="${empty waitlistEntries}">
                    <div class="card-body text-muted small">No waitlist entries.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 small">
                            <thead class="table-light">
                            <tr>
                                <th>Event / Tier</th>
                                <th>Qty</th>
                                <th>Position</th>
                                <th>Status</th>
                                <th></th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="w" items="${waitlistEntries}">
                                <tr>
                                    <td>
                                        <div class="fw-semibold"><c:out value="${w.eventTitle}"/></div>
                                        <div class="text-muted"><c:out value="${w.ticketTypeName}"/></div>
                                    </td>
                                    <td><c:out value="${w.requestedQuantity}"/></td>
                                    <td class="fw-bold">
                                        <c:choose>
                                            <c:when test="${w.queuePosition > 0}">#<c:out value="${w.queuePosition}"/></c:when>
                                            <c:otherwise>-</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><span class="badge bg-${w.status.badgeClass}"><c:out value="${w.status.label}"/></span></td>
                                    <td class="text-end">
                                        <c:if test="${w.status == 'WAITING'}">
                                            <form method="post" action="${pageContext.request.contextPath}/attendee/waitlist/leave" class="m-0">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="waitlistId" value="${w.id}">
                                                <button type="submit" class="btn btn-outline-secondary btn-sm">Leave</button>
                                            </form>
                                        </c:if>
                                    </td>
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
        <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white fw-bold py-3">Registration History</div>
            <c:choose>
                <c:when test="${empty registrations}">
                    <div class="card-body text-muted small">No registration history yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover mb-0 small">
                            <thead class="table-light">
                            <tr>
                                <th>Code</th>
                                <th>Event</th>
                                <th>Status</th>
                                <th>Date</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="r" items="${registrations}">
                                <tr>
                                    <td class="font-monospace"><c:out value="${r.registrationCode}"/></td>
                                    <td><c:out value="${r.eventTitle}"/></td>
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

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
