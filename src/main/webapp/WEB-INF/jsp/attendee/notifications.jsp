<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Notifications" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h1 class="h3 fw-bold mb-1">In-App Notifications</h1>
        <p class="text-muted small mb-0">Event updates, organizer announcements, ticket confirmations, and waitlist alerts</p>
    </div>
    <c:if test="${not empty notifications}">
        <form method="post" action="${pageContext.request.contextPath}/attendee/notifications" class="m-0">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="markAll">
            <button type="submit" class="btn btn-outline-primary btn-sm">Mark All as Read</button>
        </form>
    </c:if>
</div>

<div class="card border-0 shadow-sm">
    <c:choose>
        <c:when test="${empty notifications}">
            <div class="card-body text-center text-muted py-4">You have no notifications yet.</div>
        </c:when>
        <c:otherwise>
            <div class="list-group list-group-flush">
                <c:forEach var="n" items="${notifications}">
                    <div class="list-group-item p-3 ${!n.read ? 'bg-light border-start border-4 border-primary' : ''}">
                        <div class="d-flex justify-content-between align-items-start gap-2">
                            <div>
                                <div class="d-flex align-items-center gap-2 mb-1">
                                    <span class="badge bg-${n.category.badgeClass}"><c:out value="${n.category.label}"/></span>
                                    <c:if test="${not empty n.eventTitle}">
                                        <span class="small text-muted"><c:out value="${n.eventTitle}"/></span>
                                    </c:if>
                                    <span class="small text-muted">&bull; <c:out value="${n.formattedCreatedAt}"/></span>
                                </div>
                                <h2 class="h6 fw-bold mb-1"><c:out value="${n.title}"/></h2>
                                <p class="small text-secondary mb-0"><c:out value="${n.message}"/></p>
                            </div>
                            <c:if test="${!n.read}">
                                <form method="post" action="${pageContext.request.contextPath}/attendee/notifications" class="m-0">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="notificationId" value="${n.id}">
                                    <button type="submit" class="btn btn-outline-secondary btn-sm text-nowrap">Mark Read</button>
                                </form>
                            </c:if>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
