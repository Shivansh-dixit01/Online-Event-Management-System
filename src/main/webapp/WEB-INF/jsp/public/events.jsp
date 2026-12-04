<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Browse Events" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">Approved Events Directory</h1>
        <p class="text-muted small mb-0">Search, filter, and sort published events approved by Administrators</p>
    </div>
</div>

<form method="get" action="${pageContext.request.contextPath}/events" class="card border-0 shadow-sm p-3 mb-4">
    <div class="row g-2 align-items-end">
        <div class="col-md-4">
            <label for="q" class="form-label small fw-semibold">Keyword</label>
            <input type="text" id="q" name="q" class="form-control" placeholder="Title, venue, or topic..."
                   value="<c:out value='${q}'/>">
        </div>
        <div class="col-md-2">
            <label for="category" class="form-label small fw-semibold">Category</label>
            <select id="category" name="category" class="form-select">
                <option value="">All Categories</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="<c:out value='${cat}'/>" <c:if test="${selectedCategory == cat}">selected</c:if>>
                        <c:out value="${cat}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <label for="city" class="form-label small fw-semibold">City</label>
            <select id="city" name="city" class="form-select">
                <option value="">All Cities</option>
                <c:forEach var="cItem" items="${cities}">
                    <option value="<c:out value='${cItem}'/>" <c:if test="${selectedCity == cItem}">selected</c:if>>
                        <c:out value="${cItem}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-2">
            <label for="sort" class="form-label small fw-semibold">Sort By</label>
            <select id="sort" name="sort" class="form-select">
                <option value="date_asc" <c:if test="${selectedSort == 'date_asc'}">selected</c:if>>Soonest First</option>
                <option value="date_desc" <c:if test="${selectedSort == 'date_desc'}">selected</c:if>>Latest Date</option>
                <option value="price_asc" <c:if test="${selectedSort == 'price_asc'}">selected</c:if>>Lowest Price</option>
                <option value="popular" <c:if test="${selectedSort == 'popular'}">selected</c:if>>Most Popular</option>
            </select>
        </div>
        <div class="col-md-2 d-flex gap-2">
            <button type="submit" class="btn btn-primary flex-grow-1">Apply</button>
            <a href="${pageContext.request.contextPath}/events" class="btn btn-outline-secondary" title="Reset">
                <i class="bi bi-arrow-counterclockwise"></i>
            </a>
        </div>
    </div>
</form>

<c:choose>
    <c:when test="${empty events}">
        <div class="card border-0 shadow-sm p-5 text-center">
            <div class="display-6 text-muted mb-2"><i class="bi bi-calendar-x"></i></div>
            <h2 class="h5 fw-bold">No matching approved events found</h2>
            <p class="text-muted small mb-3">Try clearing filters or searching another keyword.</p>
            <div>
                <a href="${pageContext.request.contextPath}/events" class="btn btn-outline-primary btn-sm">Clear Filters</a>
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="row g-4">
            <c:forEach var="ev" items="${events}">
                <div class="col-md-6 col-lg-4">
                    <div class="card event-card h-100 shadow-sm">
                        <div class="card-body d-flex flex-column">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <span class="badge bg-primary-subtle text-primary-emphasis"><c:out value="${ev.category}"/></span>
                                <c:choose>
                                    <c:when test="${ev.totalTicketsAvailable > 0}">
                                        <span class="badge bg-success-subtle text-success-emphasis">
                                            <c:out value="${ev.totalTicketsAvailable}"/> seats left
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-warning-subtle text-warning-emphasis">Sold Out (Waitlist Open)</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <h2 class="h5 fw-bold mb-2">
                                <a href="${pageContext.request.contextPath}/events/detail?id=${ev.id}"
                                   class="text-decoration-none text-dark stretched-link">
                                    <c:out value="${ev.title}"/>
                                </a>
                            </h2>
                            <div class="small text-muted mb-2">
                                <div><i class="bi bi-calendar-event me-1"></i><c:out value="${ev.formattedEventDate}"/> &bull; <c:out value="${ev.formattedStartTime}"/></div>
                                <div><i class="bi bi-geo-alt me-1"></i><c:out value="${ev.venue}"/>, <c:out value="${ev.city}"/></div>
                                <div><i class="bi bi-person me-1"></i>By <c:out value="${ev.organizerName}"/></div>
                            </div>
                            <p class="small text-secondary flex-grow-1 mb-3">
                                <c:out value="${ev.description.length() > 120 ? ev.description.substring(0, 120).concat('...') : ev.description}"/>
                            </p>
                            <div class="d-flex justify-content-between align-items-center pt-2 border-top small">
                                <span class="fw-bold text-primary">
                                    <c:choose>
                                        <c:when test="${ev.minTicketPrice == 0}">Free / From &#8377;0.00</c:when>
                                        <c:otherwise>From &#8377;<fmt:formatNumber value="${ev.minTicketPrice}" minFractionDigits="2" maxFractionDigits="2"/></c:otherwise>
                                    </c:choose>
                                </span>
                                <span class="text-muted">Deadline: <c:out value="${ev.formattedRegistrationDeadline}"/></span>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
