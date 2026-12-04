package com.eventmanager.servlet;

import com.eventmanager.model.SystemActivity;
import com.eventmanager.util.DateTimeUtil;
import com.eventmanager.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet(urlPatterns = {"/admin/activity", "/admin/activity/feed"})
public class AdminActivityServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<SystemActivity> activities = services().getDashboardService().getRecentActivities(40);
        if ("/admin/activity/feed".equals(req.getServletPath())) {
            writeJsonFeed(resp, activities);
            return;
        }
        req.setAttribute("activities", activities);
        req.setAttribute("refreshSeconds", services().getSettingService().getActivityRefreshSeconds());
        forward(req, resp, "admin/activity.jsp");
    }

    private void writeJsonFeed(HttpServletResponse resp, List<SystemActivity> activities) throws IOException {
        resp.setContentType("application/json; charset=UTF-8");
        StringBuilder sb = new StringBuilder();
        sb.append("{\"items\":[");
        for (int i = 0; i < activities.size(); i++) {
            SystemActivity a = activities.get(i);
            if (i > 0) {
                sb.append(',');
            }
            sb.append('{')
                    .append("\"id\":").append(a.getId()).append(',')
                    .append("\"actorName\":\"").append(JsonUtil.escape(a.getActorName())).append("\",")
                    .append("\"actorRole\":\"").append(JsonUtil.escape(a.getActorRole())).append("\",")
                    .append("\"activityType\":\"").append(JsonUtil.escape(a.getActivityType())).append("\",")
                    .append("\"entityType\":\"").append(JsonUtil.escape(a.getEntityType())).append("\",")
                    .append("\"summary\":\"").append(JsonUtil.escape(a.getSummary())).append("\",")
                    .append("\"createdAt\":\"").append(JsonUtil.escape(DateTimeUtil.formatDateTime(a.getCreatedAt()))).append("\"")
                    .append('}');
        }
        sb.append("]}");
        try (PrintWriter out = resp.getWriter()) {
            out.print(sb);
        }
    }
}
