<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page Not Found (404)" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="card shadow-sm border-0 mx-auto my-5" style="max-width: 580px;">
    <div class="card-body p-4 text-center">
        <div class="display-4 text-warning mb-3"><i class="bi bi-compass"></i></div>
        <h2 class="h4 fw-bold">Page Not Found (404)</h2>
        <p class="text-muted">The page or event you requested could not be found.</p>
        <a href="${pageContext.request.contextPath}/events" class="btn btn-primary mt-2">Browse Approved Events</a>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
