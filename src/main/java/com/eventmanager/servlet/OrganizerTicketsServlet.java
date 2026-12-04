package com.eventmanager.servlet;

import com.eventmanager.model.Event;
import com.eventmanager.model.TicketType;
import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet(urlPatterns = {"/organizer/tickets"})
public class OrganizerTicketsServlet extends BaseServlet {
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
            List<TicketType> tiers = services().getEventService().getTicketTypesForEvent(eventId);
            req.setAttribute("selectedEvent", selected);
            req.setAttribute("ticketTypes", tiers);
            Long editTicketId = ValidationUtil.optionalLong(req.getParameter("editTicketId"));
            if (editTicketId != null) {
                tiers.stream().filter(t -> t.getId().equals(editTicketId)).findFirst()
                        .ifPresent(t -> req.setAttribute("editTicket", t));
            }
        }
        forward(req, resp, "organizer/tickets.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User organizer = currentUser(req);
        String eventIdRaw = req.getParameter("eventId");
        String redirectTarget = "/organizer/tickets" + (eventIdRaw != null ? "?eventId=" + eventIdRaw : "");
        try {
            long eventId = ValidationUtil.requireLong(eventIdRaw, "Event ID");
            String action = req.getParameter("action");
            if ("delete".equals(action)) {
                long ticketTypeId = ValidationUtil.requireLong(req.getParameter("ticketTypeId"), "Ticket tier ID");
                services().getEventService().deleteUnusedTicketType(organizer, eventId, ticketTypeId);
                setFlashSuccess(req, "Unused ticket tier removed.");
            } else {
                Long ticketTypeId = ValidationUtil.optionalLong(req.getParameter("ticketTypeId"));
                BigDecimal price = ValidationUtil.requireNonNegativeMoney(req.getParameter("price"), "Price");
                int totalQty = ValidationUtil.requireIntInRange(req.getParameter("totalQuantity"), "Total quantity", 1, 100000);
                int maxPerOrder = ValidationUtil.requireIntInRange(req.getParameter("maxPerOrder"), "Max per order", 1, 20);
                LocalDateTime salesEnd = ValidationUtil.optionalDateTime(req.getParameter("salesEndAt"));

                services().getEventService().saveTicketType(
                        organizer,
                        eventId,
                        ticketTypeId,
                        req.getParameter("name"),
                        req.getParameter("description"),
                        price,
                        totalQty,
                        maxPerOrder,
                        salesEnd);
                setFlashSuccess(req, ticketTypeId == null ? "Ticket tier created." : "Ticket tier updated.");
            }
        } catch (Exception ex) {
            handleActionError(req, resp, ex, redirectTarget);
            return;
        }
        redirect(req, resp, redirectTarget);
    }
}
