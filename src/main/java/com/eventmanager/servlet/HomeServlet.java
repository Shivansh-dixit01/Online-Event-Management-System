package com.eventmanager.servlet;

import com.eventmanager.model.Event;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"", "/home"})
public class HomeServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Event> featured = services().getEventService().browseApprovedEvents(null, null, null, "date_asc");
        if (featured.size() > 6) {
            featured = featured.subList(0, 6);
        }
        req.setAttribute("featuredEvents", featured);
        req.setAttribute("stats", services().getDashboardService().getAdminDashboardStats());
        forward(req, resp, "public/home.jsp");
    }
}
