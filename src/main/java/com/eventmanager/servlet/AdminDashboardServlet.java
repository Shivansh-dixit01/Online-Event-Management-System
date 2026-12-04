package com.eventmanager.servlet;

import com.eventmanager.model.AdminDashboardStats;
import com.eventmanager.model.EventStatus;
import com.eventmanager.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/dashboard"})
public class AdminDashboardServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        AdminDashboardStats stats = services().getDashboardService().getAdminDashboardStats();
        req.setAttribute("stats", stats);
        req.setAttribute("eventSummaries", services().getDashboardService().getAdminEventSalesSummaries());
        req.setAttribute("pendingEvents",
                services().getEventService().getEventsForAdmin(EventStatus.PENDING_APPROVAL, null));
        req.setAttribute("recentActivities", services().getDashboardService().getRecentActivities(8));

        req.setAttribute("statusLabelsJson", JsonUtil.mapKeysAsJsonArray(stats.getEventsByStatus()));
        req.setAttribute("statusCountsJson", JsonUtil.mapValuesAsJsonArray(stats.getEventsByStatus()));
        req.setAttribute("salesLabelsJson", JsonUtil.mapKeysAsJsonArray(stats.getTicketsSoldByEvent()));
        req.setAttribute("salesCountsJson", JsonUtil.mapValuesAsJsonArray(stats.getTicketsSoldByEvent()));
        forward(req, resp, "admin/dashboard.jsp");
    }
}
