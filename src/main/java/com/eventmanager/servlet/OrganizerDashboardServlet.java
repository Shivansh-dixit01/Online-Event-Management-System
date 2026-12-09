package com.eventmanager.servlet;

import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/organizer/dashboard"})
public class OrganizerDashboardServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User organizer = currentUser(req);
        List<Event> events = services().getEventService().getOrganizerEvents(organizer.getId());

        long approvedCount = events.stream().filter(e -> e.getStatus() == EventStatus.APPROVED).count();
        long pendingCount = events.stream().filter(e -> e.getStatus() == EventStatus.PENDING_APPROVAL).count();
        int totalTicketsSold = events.stream().mapToInt(Event::getTotalTicketsSold).sum();
        List<Event> upcomingEvents = events.stream()
                .filter(e -> e.isUpcoming() && e.getStatus() != EventStatus.CANCELLED)
                .toList();

        req.setAttribute("events", events);
        req.setAttribute("upcomingEvents", upcomingEvents);
        req.setAttribute("approvedCount", approvedCount);
        req.setAttribute("pendingCount", pendingCount);
        req.setAttribute("totalTicketsSold", totalTicketsSold);
        forward(req, resp, "organizer/dashboard.jsp");
    }
}
