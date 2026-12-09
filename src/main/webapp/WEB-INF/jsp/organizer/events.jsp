<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Manage My Events" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row g-4">
    <div class="col-lg-5">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">
                <c:choose>
                    <c:when test="${editEvent != null}">Edit Event: <c:out value="${editEvent.title}"/></c:when>
                    <c:otherwise>Create New Event</c:otherwise>
                </c:choose>
            </div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/organizer/events/save"
                      class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <c:if test="${editEvent != null}">
                        <input type="hidden" name="eventId" value="${editEvent.id}">
                    </c:if>

                    <div class="mb-3">
                        <label for="title" class="form-label small fw-semibold">Event Title *</label>
                        <input type="text" id="title" name="title" class="form-control" required maxlength="160"
                               value="<c:out value='${editEvent != null ? editEvent.title : ""}'/>">
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label for="category" class="form-label small fw-semibold">Category *</label>
                            <input type="text" id="category" name="category" class="form-control" required maxlength="60"
                                   placeholder="Technology, Workshop..."
                                   value="<c:out value='${editEvent != null ? editEvent.category : ""}'/>">
                        </div>
                        <div class="col-6">
                            <label for="capacity" class="form-label small fw-semibold">Venue Capacity *</label>
                            <input type="number" id="capacity" name="capacity" class="form-control" required min="1" max="100000"
                                   value="${editEvent != null ? editEvent.capacity : 100}">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="description" class="form-label small fw-semibold">Description *</label>
                        <textarea id="description" name="description" rows="3" class="form-control" required maxlength="4000"><c:out value="${editEvent != null ? editEvent.description : ''}"/></textarea>
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-4">
                            <label for="eventDate" class="form-label small fw-semibold">Date *</label>
                            <input type="date" id="eventDate" name="eventDate" class="form-control" required
                                   value="${editEvent != null ? editEvent.eventDate : ''}">
                        </div>
                        <div class="col-4">
                            <label for="startTime" class="form-label small fw-semibold">Start *</label>
                            <input type="time" id="startTime" name="startTime" class="form-control" required
                                   value="${editEvent != null ? editEvent.startTime : '10:00'}">
                        </div>
                        <div class="col-4">
                            <label for="endTime" class="form-label small fw-semibold">End</label>
                            <input type="time" id="endTime" name="endTime" class="form-control"
                                   value="${editEvent != null && editEvent.endTime != null ? editEvent.endTime : ''}">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="registrationDeadline" class="form-label small fw-semibold">Registration Deadline *</label>
                        <input type="datetime-local" id="registrationDeadline" name="registrationDeadline" class="form-control" required
                               value="${editEvent != null ? editEvent.registrationDeadlineInput : ''}">
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-7">
                            <label for="venue" class="form-label small fw-semibold">Venue Address *</label>
                            <input type="text" id="venue" name="venue" class="form-control" required maxlength="200"
                                   value="<c:out value='${editEvent != null ? editEvent.venue : ""}'/>">
                        </div>
                        <div class="col-5">
                            <label for="city" class="form-label small fw-semibold">City *</label>
                            <input type="text" id="city" name="city" class="form-control" required maxlength="100"
                                   value="<c:out value='${editEvent != null ? editEvent.city : ""}'/>">
                        </div>
                    </div>

                    <div class="form-check mb-3">
                        <input class="form-check-input" type="checkbox" id="submitImmediately" name="submitImmediately" value="true">
                        <label class="form-check-label small" for="submitImmediately">
                            Submit immediately for Administrator approval (recommended after adding ticket tiers)
                        </label>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary flex-grow-1">
                            ${editEvent != null ? 'Update Event' : 'Save & Continue to Ticket Tiers'}
                        </button>
                        <c:if test="${editEvent != null}">
                            <a href="${pageContext.request.contextPath}/organizer/events" class="btn btn-outline-secondary">Cancel</a>
                        </c:if>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <div class="col-lg-7">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">My Created Events</div>
            <c:choose>
                <c:when test="${empty events}">
                    <div class="card-body text-center text-muted py-4">You have not created any events yet.</div>
                </c:when>
                <c:otherwise>
                    <div class="list-group list-group-flush">
                        <c:forEach var="ev" items="${events}">
                            <div class="list-group-item p-3">
                                <div class="d-flex flex-column flex-md-row justify-content-between gap-2">
                                    <div>
                                        <div class="d-flex align-items-center gap-2 mb-1">
                                            <span class="badge bg-${ev.status.badgeClass}"><c:out value="${ev.status.label}"/></span>
                                            <span class="small text-muted"><c:out value="${ev.category}"/></span>
                                        </div>
                                        <h2 class="h6 fw-bold mb-1"><c:out value="${ev.title}"/></h2>
                                        <div class="small text-muted">
                                            <c:out value="${ev.formattedEventDate}"/> &bull; <c:out value="${ev.venue}"/>, <c:out value="${ev.city}"/>
                                        </div>
                                        <c:if test="${not empty ev.reviewDecisionNote}">
                                            <div class="small text-danger mt-1">
                                                <strong>Admin Note:</strong> <c:out value="${ev.reviewDecisionNote}"/>
                                            </div>
                                        </c:if>
                                    </div>

                                    <div class="d-flex flex-wrap align-items-start gap-1">
                                        <c:if test="${ev.status != 'CANCELLED'}">
                                            <a href="${pageContext.request.contextPath}/organizer/events?editId=${ev.id}"
                                               class="btn btn-outline-primary btn-sm">Edit</a>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/organizer/tickets?eventId=${ev.id}"
                                           class="btn btn-outline-secondary btn-sm">Tiers</a>
                                        <a href="${pageContext.request.contextPath}/organizer/analytics?eventId=${ev.id}"
                                           class="btn btn-outline-dark btn-sm">Stats</a>

                                        <c:if test="${ev.status.canSubmitForApproval()}">
                                            <form method="post" action="${pageContext.request.contextPath}/organizer/events/submit" class="m-0">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="eventId" value="${ev.id}">
                                                <button type="submit" class="btn btn-success btn-sm">Submit</button>
                                            </form>
                                        </c:if>

                                        <c:if test="${ev.status != 'CANCELLED'}">
                                            <form method="post" action="${pageContext.request.contextPath}/organizer/events/cancel" class="m-0">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="eventId" value="${ev.id}">
                                                <button type="submit" class="btn btn-outline-danger btn-sm"
                                                        data-confirm="Cancel this event and notify all confirmed attendees?">
                                                    Cancel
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
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
