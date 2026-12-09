package com.eventmanager.servlet;

import com.eventmanager.model.User;
import com.eventmanager.model.WaitlistEntry;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/attendee/waitlist/join", "/attendee/waitlist/leave"})
public class AttendeeWaitlistServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User attendee = currentUser(req);
        String path = req.getServletPath();
        if ("/attendee/waitlist/join".equals(path)) {
            String eventIdRaw = req.getParameter("eventId");
            try {
                long eventId = ValidationUtil.requireLong(eventIdRaw, "Event ID");
                long ticketTypeId = ValidationUtil.requireLong(req.getParameter("ticketTypeId"), "Ticket tier");
                int qty = ValidationUtil.requireIntInRange(req.getParameter("requestedQuantity"), "Quantity", 1, 10);
                WaitlistEntry entry = services().getTicketingService().joinWaitlist(
                        attendee, eventId, ticketTypeId, qty, req.getParameter("notes"));
                setFlashSuccess(req, "Added to event waitlist at position #" + entry.getQueuePosition() + ".");
                redirect(req, resp, "/events/detail?id=" + eventId);
            } catch (Exception ex) {
                handleActionError(req, resp, ex, "/events/detail?id=" + (eventIdRaw == null ? "" : eventIdRaw));
            }
            return;
        }

        try {
            long waitlistId = ValidationUtil.requireLong(req.getParameter("waitlistId"), "Waitlist entry ID");
            services().getTicketingService().leaveWaitlist(attendee, waitlistId);
            setFlashSuccess(req, "Removed from event waitlist.");
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/attendee/tickets");
            return;
        }
        redirect(req, resp, "/attendee/tickets");
    }
}
