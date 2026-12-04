package com.eventmanager.servlet;

import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/organizer/announcements"})
public class OrganizerAnnouncementsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User organizer = currentUser(req);
        req.setAttribute("events", services().getEventService().getOrganizerEvents(organizer.getId()));
        req.setAttribute("selectedEventId", ValidationUtil.optionalLong(req.getParameter("eventId")));
        forward(req, resp, "organizer/announcements.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User organizer = currentUser(req);
        try {
            long eventId = ValidationUtil.requireLong(req.getParameter("eventId"), "Event");
            int sentCount = services().getEventService().sendAnnouncementToAttendees(
                    organizer,
                    eventId,
                    req.getParameter("title"),
                    req.getParameter("message"));
            setFlashSuccess(req, "In-app announcement delivered to " + sentCount + " confirmed attendee(s).");
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/organizer/announcements");
            return;
        }
        redirect(req, resp, "/organizer/announcements");
    }
}
