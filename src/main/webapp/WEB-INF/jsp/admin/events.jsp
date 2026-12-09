<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Event Approvals" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h1 class="h3 fw-bold mb-1">Event Submissions &amp; Approvals</h1>
        <p class="text-muted small mb-0">Review organizer submissions; only approved events appear in the public directory</p>
    </div>
</div>

<form method="get" action="${pageContext.request.contextPath}/admin/events" class="card border-0 shadow-sm p-3 mb-4">
    <div class="row g-2 align-items-end">
        <div class="col-md-5">
            <label for="q" class="form-label small fw-semibold">Search Events or Organizers</label>
            <input type="text" id="q" name="q" class="form-control form-control-sm" value="<c:out value='${q}'/>">
        </div>
        <div class="col-md-4">
            <label for="status" class="form-label small fw-semibold">Lifecycle Status</label>
            <select id="status" name="status" class="form-select form-select-sm">
                <option value="">All Statuses</option>
                <c:forEach var="st" items="${statuses}">
                    <option value="${st.name()}" <c:if test="${selectedStatus == st.name()}">selected</c:if>>
                        <c:out value="${st.label}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3 d-flex gap-2">
            <button type="submit" class="btn btn-primary btn-sm flex-grow-1">Apply Filter</button>
            <a href="${pageContext.request.contextPath}/admin/events" class="btn btn-outline-secondary btn-sm">Reset</a>
        </div>
    </div>
</form>

<c:choose>
    <c:when test="${empty events}">
        <div class="card border-0 shadow-sm p-4 text-center text-muted">No events match the selected filter.</div>
    </c:when>
    <c:otherwise>
        <div class="vstack gap-3">
            <c:forEach var="ev" items="${events}">
                <div class="card border-0 shadow-sm">
                    <div class="card-body">
                        <div class="row g-3 align-items-center">
                            <div class="col-lg-7">
                                <div class="d-flex flex-wrap align-items-center gap-2 mb-1">
                                    <span class="badge bg-${ev.status.badgeClass}"><c:out value="${ev.status.label}"/></span>
                                    <span class="badge bg-light text-dark border"><c:out value="${ev.category}"/></span>
                                    <span class="small text-muted">Organizer: <c:out value="${ev.organizerName}"/></span>
                                </div>
                                <h2 class="h5 fw-bold mb-1">
                                    <a href="${pageContext.request.contextPath}/events/detail?id=${ev.id}" class="text-decoration-none">
                                        <c:out value="${ev.title}"/>
                                    </a>
                                </h2>
                                <div class="small text-muted mb-2">
                                    <i class="bi bi-calendar3 me-1"></i><c:out value="${ev.formattedEventDate}"/> at <c:out value="${ev.formattedStartTime}"/>
                                    &bull; <i class="bi bi-geo-alt me-1"></i><c:out value="${ev.venue}"/>, <c:out value="${ev.city}"/>
                                    &bull; Capacity: <c:out value="${ev.capacity}"/>
                                </div>
                                <p class="small text-secondary mb-1"><c:out value="${ev.description}"/></p>
                                <c:if test="${not empty ev.reviewDecisionNote}">
                                    <div class="small bg-light rounded p-2 mt-2">
                                        <strong>Decision Note:</strong> <c:out value="${ev.reviewDecisionNote}"/>
                                        <c:if test="${not empty ev.reviewerName}">
                                            <span class="text-muted"> (by <c:out value="${ev.reviewerName}"/> on <c:out value="${ev.formattedReviewedAt}"/>)</span>
                                        </c:if>
                                    </div>
                                </c:if>
                            </div>

                            <div class="col-lg-5">
                                <c:if test="${ev.status != 'CANCELLED'}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/events" class="bg-light p-3 rounded-3">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="eventId" value="${ev.id}">
                                        <div class="mb-2">
                                            <label class="form-label small fw-semibold mb-1" for="note-${ev.id}">
                                                Review Note (required for rejection)
                                            </label>
                                            <input type="text" id="note-${ev.id}" name="decisionNote" class="form-control form-control-sm"
                                                   maxlength="500" placeholder="Reason or verification note...">
                                        </div>
                                        <div class="d-flex gap-2">
                                            <button type="submit" name="decision" value="approve" class="btn btn-success btn-sm flex-grow-1">
                                                <i class="bi bi-check-lg me-1"></i>Approve
                                            </button>
                                            <button type="submit" name="decision" value="reject" class="btn btn-outline-danger btn-sm flex-grow-1">
                                                <i class="bi bi-x-lg me-1"></i>Reject
                                            </button>
                                        </div>
                                    </form>
                                </c:if>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
