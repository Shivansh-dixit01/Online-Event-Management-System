package com.eventmanager.servlet;

import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/attendee/notifications"})
public class AttendeeNotificationsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User attendee = currentUser(req);
        req.setAttribute("notifications",
                services().getDashboardService().getUserNotifications(attendee.getId(), 50));
        forward(req, resp, "attendee/notifications.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User attendee = currentUser(req);
        try {
            String action = req.getParameter("action");
            if ("markAll".equals(action)) {
                services().getDashboardService().markAllNotificationsRead(attendee.getId());
                setFlashSuccess(req, "All notifications marked as read.");
            } else {
                long id = ValidationUtil.requireLong(req.getParameter("notificationId"), "Notification ID");
                services().getDashboardService().markNotificationRead(id, attendee.getId());
            }
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/attendee/notifications");
            return;
        }
        redirect(req, resp, "/attendee/notifications");
    }
}
