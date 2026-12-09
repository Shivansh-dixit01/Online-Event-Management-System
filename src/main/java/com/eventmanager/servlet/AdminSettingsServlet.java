package com.eventmanager.servlet;

import com.eventmanager.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(urlPatterns = {"/admin/settings"})
public class AdminSettingsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("settingsMap", services().getSettingService().getSettingsMap());
        req.setAttribute("settingsList", services().getSettingService().getAllSettings());
        forward(req, resp, "admin/settings.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User admin = currentUser(req);
        try {
            Map<String, String> updates = new HashMap<>();
            updates.put("site_name", req.getParameter("site_name"));
            updates.put("max_tickets_per_order", req.getParameter("max_tickets_per_order"));
            updates.put("activity_refresh_seconds", req.getParameter("activity_refresh_seconds"));
            updates.put("allow_public_registration",
                    req.getParameter("allow_public_registration") != null ? "true" : "false");
            updates.put("auto_promote_waitlist",
                    req.getParameter("auto_promote_waitlist") != null ? "true" : "false");
            updates.put("maintenance_banner", req.getParameter("maintenance_banner"));

            services().getSettingService().updateSettings(admin, updates);
            setFlashSuccess(req, "System settings updated and recorded in the audit log.");
        } catch (Exception ex) {
            handleActionError(req, resp, ex, "/admin/settings");
            return;
        }
        redirect(req, resp, "/admin/settings");
    }
}
