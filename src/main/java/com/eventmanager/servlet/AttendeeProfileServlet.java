package com.eventmanager.servlet;

import com.eventmanager.model.AgeBand;
import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/attendee/profile"})
public class AttendeeProfileServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User fresh = services().getUserService().getById(currentUser(req).getId());
        refreshSessionUser(req, fresh);
        req.setAttribute("profileUser", fresh);
        req.setAttribute("ageBands", AgeBand.values());
        forward(req, resp, "attendee/profile.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User attendee = currentUser(req);
        try {
            String action = req.getParameter("action");
            if ("password".equals(action)) {
                String currentPwd = req.getParameter("currentPassword");
                String newPwd = req.getParameter("newPassword");
                String confirmPwd = req.getParameter("confirmPassword");
                if (confirmPwd == null || !confirmPwd.equals(newPwd)) {
                    throw new com.eventmanager.exception.ValidationException("New passwords do not match.");
                }
                services().getUserService().changeOwnPassword(attendee.getId(), currentPwd, newPwd);
                setFlashSuccess(req, "Password updated successfully.");
            } else {
                AgeBand band = ValidationUtil.parseEnum(AgeBand.class, req.getParameter("ageBand"), "Age band");
                boolean optIn = req.getParameter("notificationsOptIn") != null;
                User updated = services().getUserService().updateOwnProfile(
                        attendee.getId(),
                        req.getParameter("fullName"),
                        req.getParameter("city"),
                        band,
                        optIn);
                refreshSessionUser(req, updated);
                setFlashSuccess(req, "Profile and preferences saved.");
            }
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/attendee/profile");
            return;
        }
        redirect(req, resp, "/attendee/profile");
    }
}
