package com.eventmanager.servlet;

import com.eventmanager.model.EventStatus;
import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/events"})
public class AdminEventsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String statusParam = req.getParameter("status");
        String q = req.getParameter("q");
        EventStatus statusFilter = (statusParam == null || statusParam.isBlank())
                ? null : ValidationUtil.parseEnum(EventStatus.class, statusParam, "Event status");

        req.setAttribute("events", services().getEventService().getEventsForAdmin(statusFilter, q));
        req.setAttribute("statuses", EventStatus.values());
        req.setAttribute("selectedStatus", statusParam);
        req.setAttribute("q", q);
        forward(req, resp, "admin/events.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = currentUser(req);
        try {
            long eventId = ValidationUtil.requireLong(req.getParameter("eventId"), "Event ID");
            String decision = req.getParameter("decision");
            String note = req.getParameter("decisionNote");
            boolean approve = "approve".equalsIgnoreCase(decision);
            services().getEventService().reviewEventByAdmin(admin, eventId, approve, note);
            setFlashSuccess(req, approve
                    ? "Event approved and published for attendees."
                    : "Event rejected and organizer notified.");
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/admin/events");
            return;
        }
        redirect(req, resp, "/admin/events");
    }
}
