<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Sign In" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="row justify-content-center g-4">
    <div class="col-md-6 col-lg-5">
        <div class="card border-0 shadow-sm">
            <div class="card-body p-4">
                <h1 class="h4 fw-bold mb-1">Sign In to JavaTitans</h1>
                <p class="text-muted small mb-4">Access your Admin, Organizer, or Attendee workspace</p>

                <form method="post" action="${pageContext.request.contextPath}/login" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <c:if test="${not empty next}">
                        <input type="hidden" name="next" value="<c:out value='${next}'/>">
                    </c:if>

                    <div class="mb-3">
                        <label for="email" class="form-label fw-medium">Email Address</label>
                        <input type="email" id="email" name="email" class="form-control" required
                               value="<c:out value='${emailValue}'/>" placeholder="name@example.com">
                        <div class="invalid-feedback">Please enter a valid email address.</div>
                    </div>

                    <div class="mb-3">
                        <label for="password" class="form-label fw-medium">Password</label>
                        <input type="password" id="password" name="password" class="form-control" required
                               placeholder="Enter your password">
                        <div class="invalid-feedback">Password is required.</div>
                    </div>

                    <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                        <i class="bi bi-box-arrow-in-right me-1"></i>Sign In
                    </button>
                </form>

                <div class="text-center mt-3 small">
                    New attendee?
                    <a href="${pageContext.request.contextPath}/register" class="fw-semibold text-decoration-none">Create an account</a>
                </div>
            </div>
        </div>
    </div>

    <div class="col-md-6 col-lg-5">
        <div class="card border-warning shadow-sm">
            <div class="card-header bg-warning-subtle fw-semibold small">
                <i class="bi bi-info-circle-fill me-1"></i>Development-Only Demonstration Accounts
            </div>
            <div class="card-body p-3 small">
                <p class="text-muted mb-2">Use these seeded development accounts to test each role workflow:</p>
                <div class="list-group list-group-flush mb-2">
                    <button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center demo-fill"
                            data-email="admin@eventflow.local" data-pass="Admin@123">
                        <div>
                            <div class="fw-semibold">Administrator</div>
                            <div class="text-muted">admin@eventflow.local / Admin@123</div>
                        </div>
                        <span class="badge bg-dark">Fill</span>
                    </button>
                    <button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center demo-fill"
                            data-email="organizer@eventflow.local" data-pass="Organizer@123">
                        <div>
                            <div class="fw-semibold">Event Organizer</div>
                            <div class="text-muted">organizer@eventflow.local / Organizer@123</div>
                        </div>
                        <span class="badge bg-primary">Fill</span>
                    </button>
                    <button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center demo-fill"
                            data-email="attendee@eventflow.local" data-pass="Attendee@123">
                        <div>
                            <div class="fw-semibold">Attendee (Waitlist #1)</div>
                            <div class="text-muted">attendee@eventflow.local / Attendee@123</div>
                        </div>
                        <span class="badge bg-success">Fill</span>
                    </button>
                    <button type="button" class="list-group-item list-group-item-action d-flex justify-content-between align-items-center demo-fill"
                            data-email="rohan@eventflow.local" data-pass="Attendee@123">
                        <div>
                            <div class="fw-semibold">Attendee 2 (Holds Sold-Out Workshop Ticket)</div>
                            <div class="text-muted">rohan@eventflow.local / Attendee@123</div>
                        </div>
                        <span class="badge bg-info text-dark">Fill</span>
                    </button>
                </div>
                <div class="text-muted fst-italic">
                    Note: Public registration creates Attendee accounts only. Admins create or promote Organizers under Admin &rarr; Users.
                </div>
            </div>
        </div>
    </div>
</div>

<script>
document.querySelectorAll('.demo-fill').forEach(btn => {
    btn.addEventListener('click', () => {
        document.getElementById('email').value = btn.dataset.email;
        document.getElementById('password').value = btn.dataset.pass;
    });
});
</script>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
