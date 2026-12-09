<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Attendee Registration" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row justify-content-center">
    <div class="col-md-7 col-lg-6">
        <div class="card border-0 shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 fw-bold mb-1">Create Attendee Account</h1>
                <p class="text-muted small mb-4">
                    Public sign-up creates an Attendee account. Organizer roles are provisioned by Administrators.
                </p>

                <c:choose>
                    <c:when test="${!publicRegistrationAllowed}">
                        <div class="alert alert-warning mb-0">
                            Public registration is currently paused by the site administrator.
                        </div>
                    </c:when>
                    <c:otherwise>
                        <form method="post" action="${pageContext.request.contextPath}/register" class="needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                            <div class="mb-3">
                                <label for="fullName" class="form-label fw-medium">Full Name *</label>
                                <input type="text" id="fullName" name="fullName" class="form-control" required maxlength="120"
                                       value="<c:out value='${fullNameValue}'/>">
                                <div class="invalid-feedback">Please enter your full name.</div>
                            </div>

                            <div class="mb-3">
                                <label for="email" class="form-label fw-medium">Email Address *</label>
                                <input type="email" id="email" name="email" class="form-control" required maxlength="180"
                                       value="<c:out value='${emailValue}'/>">
                                <div class="invalid-feedback">Please enter a valid email address.</div>
                            </div>

                            <div class="row g-3 mb-3">
                                <div class="col-sm-6">
                                    <label for="password" class="form-label fw-medium">Password *</label>
                                    <input type="password" id="password" name="password" class="form-control"
                                           required minlength="8" maxlength="72">
                                    <div class="form-text">Minimum 8 characters.</div>
                                </div>
                                <div class="col-sm-6">
                                    <label for="confirmPassword" class="form-label fw-medium">Confirm Password *</label>
                                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                                           required minlength="8" maxlength="72">
                                </div>
                            </div>

                            <div class="row g-3 mb-4">
                                <div class="col-sm-6">
                                    <label for="city" class="form-label fw-medium">City <span class="text-muted">(Optional)</span></label>
                                    <input type="text" id="city" name="city" class="form-control" maxlength="100"
                                           value="<c:out value='${cityValue}'/>" placeholder="Leave blank if preferred">
                                </div>
                                <div class="col-sm-6">
                                    <label for="ageBand" class="form-label fw-medium">Age Band <span class="text-muted">(Optional)</span></label>
                                    <select id="ageBand" name="ageBand" class="form-select">
                                        <c:forEach var="band" items="${ageBands}">
                                            <option value="${band.name()}"
                                                    <c:if test="${ageBandValue == band.name()}">selected</c:if>>
                                                <c:out value="${band.label}"/>
                                            </option>
                                        </c:forEach>
                                    </select>
                                    <div class="form-text">Used only in anonymous aggregate organizer charts.</div>
                                </div>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                                Create Attendee Account
                            </button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
