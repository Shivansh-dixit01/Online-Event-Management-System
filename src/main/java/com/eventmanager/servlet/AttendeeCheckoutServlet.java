package com.eventmanager.servlet;

import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.model.AttendeeTicketView;
import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.TicketType;
import com.eventmanager.model.User;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(urlPatterns = {"/attendee/checkout", "/attendee/purchase", "/attendee/tickets", "/attendee/tickets/cancel"})
public class AttendeeCheckoutServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User attendee = currentUser(req);
        String path = req.getServletPath();
        if ("/attendee/tickets".equals(path)) {
            req.setAttribute("tickets", services().getTicketingService().getAttendeeTickets(attendee.getId()));
            req.setAttribute("registrations", services().getTicketingService().getAttendeeRegistrations(attendee.getId()));
            req.setAttribute("waitlistEntries", services().getTicketingService().getAttendeeWaitlistEntries(attendee.getId()));
            forward(req, resp, "attendee/tickets.jsp");
            return;
        }
        redirect(req, resp, "/events");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User attendee = currentUser(req);
        String path = req.getServletPath();

        switch (path) {
            case "/attendee/checkout" -> handlePrepareCheckout(req, resp);
            case "/attendee/purchase" -> handleConfirmPurchase(req, resp, attendee);
            case "/attendee/tickets/cancel" -> handleCancelPurchase(req, resp, attendee);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handlePrepareCheckout(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String eventIdRaw = req.getParameter("eventId");
        try {
            long eventId = ValidationUtil.requireLong(eventIdRaw, "Event ID");
            long ticketTypeId = ValidationUtil.requireLong(req.getParameter("ticketTypeId"), "Ticket tier");
            int quantity = ValidationUtil.requireIntInRange(req.getParameter("quantity"), "Quantity", 1, 20);

            Event event = services().getEventService().getEventById(eventId);
            if (event.getStatus() != EventStatus.APPROVED || !event.isRegistrationOpen()) {
                throw new BusinessRuleException("Registration is not currently open for this event.");
            }
            TicketType tier = services().getEventService().getTicketTypesForEvent(eventId).stream()
                    .filter(t -> t.getId().equals(ticketTypeId))
                    .findFirst()
                    .orElseThrow(() -> new BusinessRuleException("Ticket tier not found for this event."));

            int maxAllowed = Math.min(tier.getMaxPerOrder(), services().getSettingService().getMaxTicketsPerOrder());
            if (quantity > maxAllowed) {
                throw new BusinessRuleException("You can order at most " + maxAllowed + " ticket(s) per checkout.");
            }
            if (tier.getAvailableQuantity() < quantity) {
                throw new BusinessRuleException(tier.getAvailableQuantity() == 0
                        ? "This ticket tier is sold out. Please join the waitlist on the event page."
                        : "Only " + tier.getAvailableQuantity() + " ticket(s) left in this tier.");
            }

            BigDecimal total = tier.getPrice().multiply(BigDecimal.valueOf(quantity));
            req.setAttribute("event", event);
            req.setAttribute("ticketType", tier);
            req.setAttribute("quantity", quantity);
            req.setAttribute("totalAmount", total);
            req.setAttribute("notes", req.getParameter("notes"));
            forward(req, resp, "attendee/checkout.jsp");
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/events/detail?id=" + (eventIdRaw == null ? "" : eventIdRaw));
        }
    }

    private void handleConfirmPurchase(HttpServletRequest req, HttpServletResponse resp, User attendee)
            throws IOException {
        String eventIdRaw = req.getParameter("eventId");
        try {
            long eventId = ValidationUtil.requireLong(eventIdRaw, "Event ID");
            long ticketTypeId = ValidationUtil.requireLong(req.getParameter("ticketTypeId"), "Ticket tier");
            int quantity = ValidationUtil.requireIntInRange(req.getParameter("quantity"), "Quantity", 1, 20);
            String notes = req.getParameter("notes");
            String demoMethod = req.getParameter("demoPaymentChannel");

            AttendeeTicketView confirmed = services().getTicketingService().purchaseTickets(
                    attendee, eventId, ticketTypeId, quantity, notes, demoMethod);

            setFlashSuccess(req, "Purchase confirmed! Ticket Code: " + confirmed.getTicketCode()
                    + " (Demo Reference: " + confirmed.getDemoReference() + ").");
            redirect(req, resp, "/attendee/tickets");
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/events/detail?id=" + (eventIdRaw == null ? "" : eventIdRaw));
        }
    }

    private void handleCancelPurchase(HttpServletRequest req, HttpServletResponse resp, User attendee)
            throws IOException {
        try {
            long purchaseId = ValidationUtil.requireLong(req.getParameter("purchaseId"), "Purchase ID");
            int promoted = services().getTicketingService().cancelPurchaseAndPromoteWaitlist(attendee, purchaseId);
            String msg = "Ticket purchase cancelled and marked as Demo Refunded.";
            if (promoted > 0) {
                msg += " " + promoted + " waitlisted attendee(s) were automatically promoted to fill the freed spot(s).";
            }
            setFlashSuccess(req, msg);
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/attendee/tickets");
            return;
        }
        redirect(req, resp, "/attendee/tickets");
    }
}
