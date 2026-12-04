<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Profile & Preferences" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row g-4">
    <div class="col-lg-6">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">Personal Information &amp; Privacy Preferences</div>
            <div class="card-body p-4">
                <form method="post" action="${pageContext.request.contextPath}/attendee/profile" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="action" value="profile">

                    <div class="mb-3">
                        <label class="form-label small fw-semibold">Email Address</label>
                        <input type="email" class="form-control" value="<c:out value='${profileUser.email}'/>" disabled>
                    </div>

                    <div class="mb-3">
                        <label for="fullName" class="form-label small fw-semibold">Full Name *</label>
                        <input type="text" id="fullName" name="fullName" class="form-control" required maxlength="120"
                               value="<c:out value='${profileUser.fullName}'/>">
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label for="city" class="form-label small fw-semibold">City (Optional)</label>
                            <input type="text" id="city" name="city" class="form-control" maxlength="100"
                                   value="<c:out value='${profileUser.city}'/>" placeholder="Not provided">
                        </div>
                        <div class="col-6">
                            <label for="ageBand" class="form-label small fw-semibold">Age Band (Optional)</label>
                            <select id="ageBand" name="ageBand" class="form-select">
                                <c:forEach var="b" items="${ageBands}">
                                    <option value="${b.name()}" <c:if test="${profileUser.ageBand == b}">selected</c:if>>
                                        <c:out value="${b.label}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="form-check form-switch mb-4">
                        <input class="form-check-input" type="checkbox" id="notificationsOptIn" name="notificationsOptIn"
                               <c:if test="${profileUser.notificationsOptIn}">checked</c:if>>
                        <label class="form-check-label small" for="notificationsOptIn">
                            Receive event announcements and waitlist alerts in my inbox
                        </label>
                    </div>

                    <button type="submit" class="btn btn-primary">Save Profile</button>
                </form>
            </div>
        </div>
    </div>

    <div class="col-lg-6">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">Change Password</div>
            <div class="card-body p-4">
                <form method="post" action="${pageContext.request.contextPath}/attendee/profile" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="action" value="password">

                    <div class="mb-3">
                        <label for="currentPassword" class="form-label small fw-semibold">Current Password *</label>
                        <input type="password" id="currentPassword" name="currentPassword" class="form-control" required>
                    </div>

                    <div class="mb-3">
                        <label for="newPassword" class="form-label small fw-semibold">New Password *</label>
                        <input type="password" id="newPassword" name="newPassword" class="form-control" required minlength="8" maxlength="72">
                    </div>

                    <div class="mb-4">
                        <label for="confirmPassword" class="form-label small fw-semibold">Confirm New Password *</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required minlength="8" maxlength="72">
                    </div>

                    <button type="submit" class="btn btn-outline-primary">Update Password</button>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
