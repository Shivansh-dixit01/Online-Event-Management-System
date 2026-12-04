package com.eventmanager.servlet;

import com.eventmanager.model.Event;
import com.eventmanager.model.OrganizerEventStats;
import com.eventmanager.model.User;
import com.eventmanager.util.JsonUtil;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"/organizer/analytics"})
public class OrganizerAnalyticsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User organizer = currentUser(req);
        List<Event> myEvents = services().getEventService().getOrganizerEvents(organizer.getId());
        req.setAttribute("events", myEvents);

        Long eventId = ValidationUtil.optionalLong(req.getParameter("eventId"));
        if (eventId == null && !myEvents.isEmpty()) {
            eventId = myEvents.get(0).getId();
        }

        if (eventId != null) {
            Event selected = services().getEventService().getOwnedEvent(eventId, organizer.getId());
            OrganizerEventStats stats = services().getEventService().getOrganizerEventStats(organizer, eventId);
            req.setAttribute("selectedEvent", selected);
            req.setAttribute("stats", stats);
            req.setAttribute("registrations", services().getEventService().getRegistrationsForEvent(organizer, eventId));
            req.setAttribute("waitlistEntries", services().getEventService().getWaitlistForEvent(organizer, eventId));

            req.setAttribute("tierLabelsJson", JsonUtil.mapKeysAsJsonArray(stats.getSalesByTicketType()));
            req.setAttribute("tierCountsJson", JsonUtil.mapValuesAsJsonArray(stats.getSalesByTicketType()));
            req.setAttribute("cityLabelsJson", JsonUtil.mapKeysAsJsonArray(stats.getCityDistribution()));
            req.setAttribute("cityCountsJson", JsonUtil.mapValuesAsJsonArray(stats.getCityDistribution()));
            req.setAttribute("ageLabelsJson", JsonUtil.mapKeysAsJsonArray(stats.getAgeBandDistribution()));
            req.setAttribute("ageCountsJson", JsonUtil.mapValuesAsJsonArray(stats.getAgeBandDistribution()));
        }
        forward(req, resp, "organizer/analytics.jsp");
    }
}
