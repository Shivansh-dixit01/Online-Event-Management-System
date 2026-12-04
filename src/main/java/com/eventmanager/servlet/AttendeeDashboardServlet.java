package com.eventmanager.servlet;

import com.eventmanager.model.AttendeeTicketView;
import com.eventmanager.model.Notification;
import com.eventmanager.model.User;
import com.eventmanager.model.WaitlistEntry;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet(urlPatterns = {"/attendee/dashboard"})
public class AttendeeDashboardServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User attendee = currentUser(req);
        List<AttendeeTicketView> tickets = services().getTicketingService().getAttendeeTickets(attendee.getId());
        List<AttendeeTicketView> upcomingTickets = tickets.stream()
                .filter(t -> "ACTIVE".equals(t.getPurchaseStatus())
                        && t.getEventDate() != null
                        && !t.getEventDate().isBefore(LocalDate.now()))
                .toList();
        List<WaitlistEntry> waitlists = services().getTicketingService().getAttendeeWaitlistEntries(attendee.getId());
        List<Notification> notifications = services().getDashboardService().getUserNotifications(attendee.getId(), 5);

        req.setAttribute("upcomingTickets", upcomingTickets);
        req.setAttribute("totalTicketOrders", tickets.size());
        req.setAttribute("waitlistEntries", waitlists);
        req.setAttribute("recentNotifications", notifications);
        forward(req, resp, "attendee/dashboard.jsp");
    }
}
