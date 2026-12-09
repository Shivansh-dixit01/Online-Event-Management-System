package com.eventmanager.servlet;

import com.eventmanager.model.AgeBand;
import com.eventmanager.model.Role;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/users"})
public class AdminUsersServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = req.getParameter("q");
        String roleParam = req.getParameter("role");
        String statusParam = req.getParameter("status");
        Long editId = ValidationUtil.optionalLong(req.getParameter("editId"));

        Role roleFilter = (roleParam == null || roleParam.isBlank())
                ? null : ValidationUtil.parseEnum(Role.class, roleParam, "Role");
        UserStatus statusFilter = (statusParam == null || statusParam.isBlank())
                ? null : ValidationUtil.parseEnum(UserStatus.class, statusParam, "Status");

        req.setAttribute("users", services().getUserService().listUsers(q, roleFilter, statusFilter));
        req.setAttribute("roles", Role.values());
        req.setAttribute("statuses", UserStatus.values());
        req.setAttribute("ageBands", AgeBand.values());
        req.setAttribute("q", q);
        req.setAttribute("selectedRole", roleParam);
        req.setAttribute("selectedStatus", statusParam);
        if (editId != null) {
            req.setAttribute("editUser", services().getUserService().getById(editId));
        }
        forward(req, resp, "admin/users.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = currentUser(req);
        String action = req.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "create" -> {
                    Role role = ValidationUtil.parseEnum(Role.class, req.getParameter("role"), "Role");
                    UserStatus status = ValidationUtil.parseEnum(UserStatus.class, req.getParameter("status"), "Status");
                    AgeBand ageBand = parseOptionalAgeBand(req.getParameter("ageBand"));
                    services().getUserService().createUserByAdmin(
                            admin,
                            req.getParameter("fullName"),
                            req.getParameter("email"),
                            req.getParameter("password"),
                            role,
                            status,
                            req.getParameter("city"),
                            ageBand);
                    setFlashSuccess(req, "User account created successfully.");
                }
                case "update" -> {
                    long userId = ValidationUtil.requireLong(req.getParameter("userId"), "User ID");
                    Role role = ValidationUtil.parseEnum(Role.class, req.getParameter("role"), "Role");
                    UserStatus status = ValidationUtil.parseEnum(UserStatus.class, req.getParameter("status"), "Status");
                    AgeBand ageBand = parseOptionalAgeBand(req.getParameter("ageBand"));
                    services().getUserService().updateUserByAdmin(
                            admin,
                            userId,
                            req.getParameter("fullName"),
                            req.getParameter("email"),
                            role,
                            status,
                            req.getParameter("city"),
                            ageBand,
                            req.getParameter("newPassword"));
                    setFlashSuccess(req, "User account updated.");
                }
                case "toggleStatus" -> {
                    long userId = ValidationUtil.requireLong(req.getParameter("userId"), "User ID");
                    UserStatus nextStatus = ValidationUtil.parseEnum(UserStatus.class, req.getParameter("nextStatus"), "Status");
                    services().getUserService().toggleUserStatus(admin, userId, nextStatus);
                    setFlashSuccess(req, "User status updated to " + nextStatus.getLabel() + ".");
                }
                case "delete" -> {
                    long userId = ValidationUtil.requireLong(req.getParameter("userId"), "User ID");
                    String msg = services().getUserService().deleteOrDisableUser(admin, userId);
                    setFlashSuccess(req, msg);
                }
                default -> setFlashError(req, "Unknown user action.");
            }
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/admin/users");
            return;
        }
        redirect(req, resp, "/admin/users");
    }

    private AgeBand parseOptionalAgeBand(String raw) {
        if (raw == null || raw.isBlank()) {
            return AgeBand.NOT_PROVIDED;
        }
        return ValidationUtil.parseEnum(AgeBand.class, raw, "Age band");
    }
}
