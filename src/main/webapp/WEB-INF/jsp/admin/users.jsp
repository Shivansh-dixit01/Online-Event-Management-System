<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="User & Role Management" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h1 class="h3 fw-bold mb-1">User &amp; Role Management</h1>
        <p class="text-muted small mb-0">Create Event Organizers or Admins, promote attendees, and activate/deactivate accounts</p>
    </div>
</div>

<div class="row g-4">
    <div class="col-lg-4">
        <div class="card border-0 shadow-sm">
            <div class="card-header bg-white fw-bold py-3">
                <c:choose>
                    <c:when test="${editUser != null}">Edit User #<c:out value="${editUser.id}"/></c:when>
                    <c:otherwise>Create User / Provision Organizer</c:otherwise>
                </c:choose>
            </div>
            <div class="card-body">
                <form method="post" action="${pageContext.request.contextPath}/admin/users" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="action" value="${editUser != null ? 'update' : 'create'}">
                    <c:if test="${editUser != null}">
                        <input type="hidden" name="userId" value="${editUser.id}">
                    </c:if>

                    <div class="mb-3">
                        <label for="fullName" class="form-label small fw-semibold">Full Name *</label>
                        <input type="text" id="fullName" name="fullName" class="form-control" required maxlength="120"
                               value="<c:out value='${editUser != null ? editUser.fullName : ""}'/>">
                    </div>

                    <div class="mb-3">
                        <label for="email" class="form-label small fw-semibold">Email *</label>
                        <input type="email" id="email" name="email" class="form-control" required maxlength="180"
                               value="<c:out value='${editUser != null ? editUser.email : ""}'/>">
                    </div>

                    <div class="mb-3">
                        <c:choose>
                            <c:when test="${editUser != null}">
                                <label for="newPassword" class="form-label small fw-semibold">New Password (optional)</label>
                                <input type="password" id="newPassword" name="newPassword" class="form-control" minlength="8" maxlength="72"
                                       placeholder="Leave blank to keep current password">
                            </c:when>
                            <c:otherwise>
                                <label for="password" class="form-label small fw-semibold">Initial Password *</label>
                                <input type="password" id="password" name="password" class="form-control" required minlength="8" maxlength="72">
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label for="role" class="form-label small fw-semibold">Role *</label>
                            <select id="role" name="role" class="form-select" required>
                                <c:forEach var="r" items="${roles}">
                                    <option value="${r.name()}"
                                            <c:if test="${(editUser != null && editUser.role == r) || (editUser == null && r == 'ORGANIZER')}">selected</c:if>>
                                        <c:out value="${r.displayName}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-6">
                            <label for="status" class="form-label small fw-semibold">Status *</label>
                            <select id="status" name="status" class="form-select" required>
                                <c:forEach var="s" items="${statuses}">
                                    <option value="${s.name()}"
                                            <c:if test="${editUser != null && editUser.status == s}">selected</c:if>>
                                        <c:out value="${s.label}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="row g-2 mb-3">
                        <div class="col-6">
                            <label for="city" class="form-label small fw-semibold">City</label>
                            <input type="text" id="city" name="city" class="form-control" maxlength="100"
                                   value="<c:out value='${editUser != null ? editUser.city : ""}'/>">
                        </div>
                        <div class="col-6">
                            <label for="ageBand" class="form-label small fw-semibold">Age Band</label>
                            <select id="ageBand" name="ageBand" class="form-select">
                                <c:forEach var="b" items="${ageBands}">
                                    <option value="${b.name()}"
                                            <c:if test="${editUser != null && editUser.ageBand == b}">selected</c:if>>
                                        <c:out value="${b.label}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary flex-grow-1">
                            <c:choose>
                                <c:when test="${editUser != null}">Save Changes</c:when>
                                <c:otherwise>Create User</c:otherwise>
                            </c:choose>
                        </button>
                        <c:if test="${editUser != null}">
                            <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary">Cancel</a>
                        </c:if>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <div class="col-lg-8">
        <form method="get" action="${pageContext.request.contextPath}/admin/users" class="card border-0 shadow-sm p-3 mb-3">
            <div class="row g-2 align-items-end">
                <div class="col-md-5">
                    <label for="q" class="form-label small fw-semibold">Search</label>
                    <input type="text" id="q" name="q" class="form-control form-control-sm" placeholder="Name or email..."
                           value="<c:out value='${q}'/>">
                </div>
                <div class="col-md-3">
                    <label for="roleFilter" class="form-label small fw-semibold">Role</label>
                    <select id="roleFilter" name="role" class="form-select form-select-sm">
                        <option value="">All Roles</option>
                        <c:forEach var="r" items="${roles}">
                            <option value="${r.name()}" <c:if test="${selectedRole == r.name()}">selected</c:if>>
                                <c:out value="${r.displayName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label for="statusFilter" class="form-label small fw-semibold">Status</label>
                    <select id="statusFilter" name="status" class="form-select form-select-sm">
                        <option value="">All</option>
                        <c:forEach var="s" items="${statuses}">
                            <option value="${s.name()}" <c:if test="${selectedStatus == s.name()}">selected</c:if>>
                                <c:out value="${s.label}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2 d-flex gap-1">
                    <button type="submit" class="btn btn-primary btn-sm flex-grow-1">Filter</button>
                    <a href="${pageContext.request.contextPath}/admin/users" class="btn btn-outline-secondary btn-sm">Reset</a>
                </div>
            </div>
        </form>

        <div class="card border-0 shadow-sm">
            <div class="table-responsive">
                <table class="table table-hover mb-0 small">
                    <thead class="table-light">
                    <tr>
                        <th>User</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>City</th>
                        <th class="text-end">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="u" items="${users}">
                        <tr>
                            <td>
                                <div class="fw-semibold"><c:out value="${u.fullName}"/></div>
                                <div class="text-muted"><c:out value="${u.email}"/></div>
                            </td>
                            <td><span class="badge bg-primary-subtle text-primary-emphasis"><c:out value="${u.role.displayName}"/></span></td>
                            <td><span class="badge bg-${u.status.badgeClass}"><c:out value="${u.status.label}"/></span></td>
                            <td><c:out value="${empty u.city ? 'Not provided' : u.city}"/></td>
                            <td class="text-end">
                                <div class="d-inline-flex gap-1">
                                    <a href="${pageContext.request.contextPath}/admin/users?editId=${u.id}"
                                       class="btn btn-outline-primary btn-sm">Edit</a>
                                    <c:if test="${u.id != sessionScope.currentUser.id}">
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users" class="m-0">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="toggleStatus">
                                            <input type="hidden" name="userId" value="${u.id}">
                                            <input type="hidden" name="nextStatus" value="${u.active ? 'INACTIVE' : 'ACTIVE'}">
                                            <button type="submit" class="btn btn-outline-secondary btn-sm">
                                                ${u.active ? 'Deactivate' : 'Activate'}
                                            </button>
                                        </form>
                                        <form method="post" action="${pageContext.request.contextPath}/admin/users" class="m-0">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="userId" value="${u.id}">
                                            <button type="submit" class="btn btn-outline-danger btn-sm"
                                                    data-confirm="Delete user (or safely deactivate if historical records exist)?">
                                                Delete
                                            </button>
                                        </form>
                                    </c:if>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
