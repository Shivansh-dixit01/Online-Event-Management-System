<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Access Denied (403)" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="card shadow-sm border-0 mx-auto my-5" style="max-width: 580px;">
    <div class="card-body p-4 text-center">
        <div class="display-4 text-danger mb-3"><i class="bi bi-shield-lock-fill"></i></div>
        <h2 class="h4 fw-bold">Access Denied (403)</h2>
        <p class="text-muted">
            <c:out value="${errorMessage != null ? errorMessage : 'You do not have permission to access this resource or your form session expired.'}"/>
        </p>
        <a href="${pageContext.request.contextPath}/home" class="btn btn-primary mt-2">Return to Home</a>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
