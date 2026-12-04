<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="System Settings" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">
                <i class="bi bi-sliders me-2 text-primary"></i>Configurable System Settings
            </div>
            <div class="card-body p-4">
                <form method="post" action="${pageContext.request.contextPath}/admin/settings" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                    <div class="mb-3">
                        <label for="site_name" class="form-label fw-semibold">Platform Site Name</label>
                        <input type="text" id="site_name" name="site_name" class="form-control" required maxlength="120"
                               value="<c:out value='${settingsMap["site_name"]}'/>">
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label for="max_tickets_per_order" class="form-label fw-semibold">Max Tickets Per Order (Global Cap)</label>
                            <input type="number" id="max_tickets_per_order" name="max_tickets_per_order" class="form-control"
                                   min="1" max="20" required value="<c:out value='${settingsMap["max_tickets_per_order"]}'/>">
                        </div>
                        <div class="col-md-6">
                            <label for="activity_refresh_seconds" class="form-label fw-semibold">Activity Auto-Refresh Interval (sec)</label>
                            <input type="number" id="activity_refresh_seconds" name="activity_refresh_seconds" class="form-control"
                                   min="5" max="120" required value="<c:out value='${settingsMap["activity_refresh_seconds"]}'/>">
                        </div>
                    </div>

                    <div class="mb-3">
                        <label for="maintenance_banner" class="form-label fw-semibold">Global Announcement / Maintenance Banner</label>
                        <input type="text" id="maintenance_banner" name="maintenance_banner" class="form-control" maxlength="250"
                               value="<c:out value='${settingsMap["maintenance_banner"]}'/>"
                               placeholder="Leave empty to hide banner">
                    </div>

                    <div class="form-check form-switch mb-2">
                        <input class="form-check-input" type="checkbox" id="allow_public_registration" name="allow_public_registration"
                               <c:if test="${settingsMap['allow_public_registration'] == 'true'}">checked</c:if>>
                        <label class="form-check-label fw-medium" for="allow_public_registration">
                            Allow public attendee self-registration
                        </label>
                    </div>

                    <div class="form-check form-switch mb-4">
                        <input class="form-check-input" type="checkbox" id="auto_promote_waitlist" name="auto_promote_waitlist"
                               <c:if test="${settingsMap['auto_promote_waitlist'] == 'true'}">checked</c:if>>
                        <label class="form-check-label fw-medium" for="auto_promote_waitlist">
                            Automatically promote waitlisted attendees when tickets are cancelled
                        </label>
                    </div>

                    <button type="submit" class="btn btn-primary px-4">Save Configuration</button>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
