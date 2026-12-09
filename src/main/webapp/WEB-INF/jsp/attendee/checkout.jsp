<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Demo Ticket Checkout" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="alert alert-info border-info shadow-sm mb-4">
            <div class="fw-bold"><i class="bi bi-shield-exclamation me-1"></i>Demo Payment Simulation Only</div>
            <div class="small">
                This educational environment simulates ticket checkout without collecting real credit/debit card numbers,
                CVVs, or processing real monetary charges.
            </div>
        </div>

        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">Confirm Event Registration &amp; Demo Purchase</div>
            <div class="card-body p-4">
                <h2 class="h5 fw-bold mb-1"><c:out value="${event.title}"/></h2>
                <p class="small text-muted mb-3">
                    <c:out value="${event.formattedEventDate}"/> at <c:out value="${event.formattedStartTime}"/>
                    &bull; <c:out value="${event.venue}"/>, <c:out value="${event.city}"/>
                </p>

                <div class="bg-light rounded-3 p-3 mb-4 small">
                    <div class="d-flex justify-content-between mb-1">
                        <span>Ticket Tier</span>
                        <span class="fw-semibold"><c:out value="${ticketType.name}"/></span>
                    </div>
                    <div class="d-flex justify-content-between mb-1">
                        <span>Quantity</span>
                        <span class="fw-semibold"><c:out value="${quantity}"/></span>
                    </div>
                    <div class="d-flex justify-content-between mb-2">
                        <span>Unit Price</span>
                        <span>&#8377;<fmt:formatNumber value="${ticketType.price}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                    <div class="d-flex justify-content-between border-top pt-2 fs-6 fw-bold text-primary">
                        <span>Demo Order Total</span>
                        <span>&#8377;<fmt:formatNumber value="${totalAmount}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    </div>
                </div>

                <form method="post" action="${pageContext.request.contextPath}/attendee/purchase">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="eventId" value="${event.id}">
                    <input type="hidden" name="ticketTypeId" value="${ticketType.id}">
                    <input type="hidden" name="quantity" value="${quantity}">

                    <div class="mb-3">
                        <label class="form-label fw-semibold small">Simulated Checkout Channel</label>
                        <select name="demoPaymentChannel" class="form-select">
                            <option value="DEMO_WALLET">Demo Wallet Simulation (Instant Confirm)</option>
                            <option value="DEMO_INSTANT_PASS">Demo Express Checkout (No Real Card)</option>
                        </select>
                    </div>

                    <div class="mb-4">
                        <label for="notes" class="form-label fw-semibold small">Attendee Notes (Optional)</label>
                        <input type="text" id="notes" name="notes" class="form-control" maxlength="300"
                               value="<c:out value='${notes}'/>" placeholder="Accessibility or seating preference...">
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-success flex-grow-1 fw-semibold py-2">
                            <i class="bi bi-check2-circle me-1"></i>Complete Demo Checkout &amp; Issue Ticket
                        </button>
                        <a href="${pageContext.request.contextPath}/events/detail?id=${event.id}" class="btn btn-outline-secondary">
                            Back
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
