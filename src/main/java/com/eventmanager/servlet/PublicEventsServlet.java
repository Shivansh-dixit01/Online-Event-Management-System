package com.eventmanager.servlet;

import com.eventmanager.exception.ResourceNotFoundException;
import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.Role;
import com.eventmanager.model.TicketType;
import com.eventmanager.model.User;
import com.eventmanager.model.WaitlistEntry;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/events", "/events/detail"})
public class PublicEventsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/events".equals(path)) {
            String q = req.getParameter("q");
            String category = req.getParameter("category");
            String city = req.getParameter("city");
            String sort = req.getParameter("sort");

            List<Event> events = services().getEventService().browseApprovedEvents(q, category, city, sort);
            req.setAttribute("events", events);
            req.setAttribute("categories", services().getEventService().getApprovedCategories());
            req.setAttribute("cities", services().getEventService().getApprovedCities());
            req.setAttribute("q", q);
            req.setAttribute("selectedCategory", category);
            req.setAttribute("selectedCity", city);
            req.setAttribute("selectedSort", sort == null ? "date_asc" : sort);
            forward(req, resp, "public/events.jsp");
            return;
        }

        long id = ValidationUtil.requireLong(req.getParameter("id"), "Event ID");
        Event event = services().getEventService().getEventById(id);
        User current = currentUser(req);
        boolean canPreview = current != null && (current.getRole() == Role.ADMIN
                || (current.getRole() == Role.ORGANIZER && event.getOrganizerId().equals(current.getId())));
        if (event.getStatus() != EventStatus.APPROVED && !canPreview) {
            throw new ResourceNotFoundException("This event is not currently published.");
        }

        List<TicketType> ticketTypes = services().getEventService().getTicketTypesForEvent(id);
        req.setAttribute("event", event);
        req.setAttribute("ticketTypes", ticketTypes);
        req.setAttribute("maxTicketsPerOrder", services().getSettingService().getMaxTicketsPerOrder());

        if (current != null && current.getRole() == Role.ATTENDEE) {
            List<WaitlistEntry> myWaitlists = services().getTicketingService().getAttendeeWaitlistEntries(current.getId());
            req.setAttribute("myWaitlists", myWaitlists);
        }
        forward(req, resp, "public/event-detail.jsp");
    }
}
