<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Ticket Tiers" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">Ticket Types &amp; Inventory</h1>
        <p class="text-muted small mb-0">Configure pricing, quantities, and per-order caps for your events</p>
    </div>
    <form method="get" action="${pageContext.request.contextPath}/organizer/tickets" class="d-flex gap-2">
        <select name="eventId" class="form-select form-select-sm" onchange="this.form.submit()">
            <c:forEach var="ev" items="${events}">
                <option value="${ev.id}" <c:if test="${selectedEvent != null && selectedEvent.id == ev.id}">selected</c:if>>
                    <c:out value="${ev.title}"/> (<c:out value="${ev.status.label}"/>)
                </option>
            </c:forEach>
        </select>
    </form>
</div>

<c:choose>
    <c:when test="${selectedEvent == null}">
        <div class="card border-0 shadow-sm p-4 text-center text-muted">
            Create an event first under <a href="${pageContext.request.contextPath}/organizer/events">My Events</a>.
        </div>
    </c:when>
    <c:otherwise>
        <div class="row g-4">
            <div class="col-lg-5">
                <div class="card border-0 shadow-sm">
                    <div class="card-header bg-white fw-bold py-3">
                        ${editTicket != null ? 'Edit Ticket Tier' : 'Add Ticket Tier'} &mdash; <c:out value="${selectedEvent.title}"/>
                    </div>
                    <div class="card-body">
                        <form method="post" action="${pageContext.request.contextPath}/organizer/tickets"
                              class="needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="eventId" value="${selectedEvent.id}">
                            <c:if test="${editTicket != null}">
                                <input type="hidden" name="ticketTypeId" value="${editTicket.id}">
                            </c:if>

                            <div class="mb-3">
                                <label for="name" class="form-label small fw-semibold">Tier Name *</label>
                                <input type="text" id="name" name="name" class="form-control" required maxlength="80"
                                       placeholder="General Admission, VIP Pass..."
                                       value="<c:out value='${editTicket != null ? editTicket.name : ""}'/>">
                            </div>

                            <div class="mb-3">
                                <label for="description" class="form-label small fw-semibold">Perks / Description</label>
                                <input type="text" id="description" name="description" class="form-control" maxlength="255"
                                       value="<c:out value='${editTicket != null ? editTicket.description : ""}'/>">
                            </div>

                            <div class="row g-2 mb-3">
                                <div class="col-4">
                                    <label for="price" class="form-label small fw-semibold">Price (&#8377;) *</label>
                                    <input type="number" id="price" name="price" class="form-control" required
                                           step="0.01" min="0" value="${editTicket != null ? editTicket.price : '0.00'}">
                                </div>
                                <div class="col-4">
                                    <label for="totalQuantity" class="form-label small fw-semibold">Total Qty *</label>
                                    <input type="number" id="totalQuantity" name="totalQuantity" class="form-control" required
                                           min="1" max="100000" value="${editTicket != null ? editTicket.totalQuantity : 50}">
                                </div>
                                <div class="col-4">
                                    <label for="maxPerOrder" class="form-label small fw-semibold">Max/Order *</label>
                                    <input type="number" id="maxPerOrder" name="maxPerOrder" class="form-control" required
                                           min="1" max="20" value="${editTicket != null ? editTicket.maxPerOrder : 5}">
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="salesEndAt" class="form-label small fw-semibold">Sales End (optional)</label>
                                <input type="datetime-local" id="salesEndAt" name="salesEndAt" class="form-control"
                                       value="${editTicket != null ? editTicket.salesEndAtInput : ''}">
                            </div>

                            <div class="d-flex gap-2">
                                <button type="submit" class="btn btn-primary flex-grow-1">
                                    ${editTicket != null ? 'Update Ticket Tier' : 'Add Ticket Tier'}
                                </button>
                                <c:if test="${editTicket != null}">
                                    <a href="${pageContext.request.contextPath}/organizer/tickets?eventId=${selectedEvent.id}"
                                       class="btn btn-outline-secondary">Cancel</a>
                                </c:if>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="col-lg-7">
                <div class="card border-0 shadow-sm mb-3">
                    <div class="card-header bg-white d-flex justify-content-between align-items-center py-3">
                        <span class="fw-bold">Configured Ticket Tiers</span>
                        <c:if test="${selectedEvent.status.canSubmitForApproval() && not empty ticketTypes}">
                            <form method="post" action="${pageContext.request.contextPath}/organizer/events/submit" class="m-0">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="eventId" value="${selectedEvent.id}">
                                <button type="submit" class="btn btn-success btn-sm">Submit Event for Approval</button>
                            </form>
                        </c:if>
                    </div>
                    <c:choose>
                        <c:when test="${empty ticketTypes}">
                            <div class="card-body text-center text-muted py-4">No ticket tiers yet. Add at least one tier on the left.</div>
                        </c:when>
                        <c:otherwise>
                            <div class="table-responsive">
                                <table class="table table-hover mb-0 small">
                                    <thead class="table-light">
                                    <tr>
                                        <th>Tier</th>
                                        <th class="text-end">Price</th>
                                        <th class="text-end">Sold / Total</th>
                                        <th class="text-end">Available</th>
                                        <th class="text-end">Actions</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="t" items="${ticketTypes}">
                                        <tr>
                                            <td>
                                                <div class="fw-semibold"><c:out value="${t.name}"/></div>
                                                <div class="text-muted"><c:out value="${t.description}"/></div>
                                            </td>
                                            <td class="text-end">&#8377;<fmt:formatNumber value="${t.price}" minFractionDigits="2" maxFractionDigits="2"/></td>
                                            <td class="text-end"><c:out value="${t.soldQuantity}"/> / <c:out value="${t.totalQuantity}"/></td>
                                            <td class="text-end fw-semibold"><c:out value="${t.availableQuantity}"/></td>
                                            <td class="text-end">
                                                <div class="d-inline-flex gap-1">
                                                    <a href="${pageContext.request.contextPath}/organizer/tickets?eventId=${selectedEvent.id}&editTicketId=${t.id}"
                                                       class="btn btn-outline-primary btn-sm">Edit</a>
                                                    <form method="post" action="${pageContext.request.contextPath}/organizer/tickets" class="m-0">
                                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                        <input type="hidden" name="action" value="delete">
                                                        <input type="hidden" name="eventId" value="${selectedEvent.id}">
                                                        <input type="hidden" name="ticketTypeId" value="${t.id}">
                                                        <button type="submit" class="btn btn-outline-danger btn-sm"
                                                                data-confirm="Remove this unused ticket tier?">Delete</button>
                                                    </form>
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
            </div>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
