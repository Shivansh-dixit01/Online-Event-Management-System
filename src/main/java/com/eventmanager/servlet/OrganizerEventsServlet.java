package com.eventmanager.servlet;

import com.eventmanager.model.Event;
import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@WebServlet(urlPatterns = {
        "/organizer/events",
        "/organizer/events/save",
        "/organizer/events/submit",
        "/organizer/events/cancel"
})
public class OrganizerEventsServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User organizer = currentUser(req);
        Long editId = ValidationUtil.optionalLong(req.getParameter("editId"));
        if (editId != null) {
            req.setAttribute("editEvent", services().getEventService().getOwnedEvent(editId, organizer.getId()));
        }
        req.setAttribute("events", services().getEventService().getOrganizerEvents(organizer.getId()));
        forward(req, resp, "organizer/events.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User organizer = currentUser(req);
        String path = req.getServletPath();

        try {
            switch (path) {
                case "/organizer/events/save" -> {
                    Long eventId = ValidationUtil.optionalLong(req.getParameter("eventId"));
                    LocalDate eventDate = ValidationUtil.requireDate(req.getParameter("eventDate"), "Event date");
                    LocalTime startTime = ValidationUtil.requireTime(req.getParameter("startTime"), "Start time");
                    LocalTime endTime = ValidationUtil.optionalTime(req.getParameter("endTime"));
                    LocalDateTime deadline = ValidationUtil.requireDateTime(
                            req.getParameter("registrationDeadline"), "Registration deadline");
                    int capacity = ValidationUtil.requireIntInRange(req.getParameter("capacity"), "Capacity", 1, 100000);
                    boolean submitImmediately = "true".equalsIgnoreCase(req.getParameter("submitImmediately"));

                    Event saved = services().getEventService().saveEvent(
                            organizer,
                            eventId,
                            req.getParameter("title"),
                            req.getParameter("category"),
                            req.getParameter("description"),
                            eventDate,
                            startTime,
                            endTime,
                            deadline,
                            req.getParameter("venue"),
                            req.getParameter("city"),
                            capacity,
                            submitImmediately);
                    setFlashSuccess(req, submitImmediately
                            ? "Event \"" + saved.getTitle() + "\" saved and submitted for Admin approval."
                            : "Event \"" + saved.getTitle() + "\" saved.");
                    redirect(req, resp, "/organizer/tickets?eventId=" + saved.getId());
                }
                case "/organizer/events/submit" -> {
                    long eventId = ValidationUtil.requireLong(req.getParameter("eventId"), "Event ID");
                    services().getEventService().submitForApproval(organizer, eventId);
                    setFlashSuccess(req, "Event submitted for Administrator review.");
                    redirect(req, resp, "/organizer/events");
                }
                case "/organizer/events/cancel" -> {
                    long eventId = ValidationUtil.requireLong(req.getParameter("eventId"), "Event ID");
                    services().getEventService().cancelEventByOrganizer(organizer, eventId);
                    setFlashSuccess(req, "Event cancelled and registered attendees have been notified.");
                    redirect(req, resp, "/organizer/events");
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/organizer/events");
        }
    }
}
