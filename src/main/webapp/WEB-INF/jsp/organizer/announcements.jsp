<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Send Announcements" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">
                <i class="bi bi-megaphone me-2 text-primary"></i>Broadcast In-App Announcement to Registered Attendees
            </div>
            <div class="card-body p-4">
                <form method="post" action="${pageContext.request.contextPath}/organizer/announcements"
                      class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="mb-3">
                        <label for="eventId" class="form-label fw-semibold">Select Event *</label>
                        <select id="eventId" name="eventId" class="form-select" required>
                            <c:forEach var="ev" items="${events}">
                                <option value="${ev.id}" <c:if test="${selectedEventId == ev.id}">selected</c:if>>
                                    <c:out value="${ev.title}"/> (<c:out value="${ev.status.label}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label for="title" class="form-label fw-semibold">Announcement Subject *</label>
                        <input type="text" id="title" name="title" class="form-control" required maxlength="160"
                               placeholder="Schedule update, check-in gate info, or speaker note">
                    </div>

                    <div class="mb-4">
                        <label for="message" class="form-label fw-semibold">Message *</label>
                        <textarea id="message" name="message" rows="5" class="form-control" required maxlength="2000"
                                  placeholder="Write your update for confirmed attendees..."></textarea>
                    </div>

                    <button type="submit" class="btn btn-primary px-4">
                        <i class="bi bi-send me-1"></i>Deliver In-App Notification
                    </button>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
