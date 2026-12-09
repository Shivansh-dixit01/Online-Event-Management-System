<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Unexpected Error (500)" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="card shadow-sm border-0 mx-auto my-5" style="max-width: 580px;">
    <div class="card-body p-4 text-center">
        <div class="display-4 text-danger mb-3"><i class="bi bi-exclamation-octagon-fill"></i></div>
        <h2 class="h4 fw-bold">Something Went Wrong</h2>
        <p class="text-muted">
            We could not complete that request right now. Please verify your input or database connection and try again.
        </p>
        <a href="${pageContext.request.contextPath}/home" class="btn btn-primary mt-2">Back to Home</a>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
