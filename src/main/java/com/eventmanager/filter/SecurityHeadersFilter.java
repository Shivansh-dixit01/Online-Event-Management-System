package com.eventmanager.filter;

import com.eventmanager.model.User;
import com.eventmanager.service.ServiceRegistry;
import com.eventmanager.util.CsrfTokenUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Sets baseline HTTP security headers, UTF-8 encoding, and global layout attributes.
 */
public class SecurityHeadersFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        resp.setHeader("X-Frame-Options", "SAMEORIGIN");
        resp.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        String path = req.getRequestURI();
        if (!path.contains("/assets/")) {
            resp.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
            resp.setHeader("Pragma", "no-cache");

            HttpSession session = req.getSession(true);
            CsrfTokenUtil.getOrCreateToken(session);

            ServiceRegistry registry = (ServiceRegistry) req.getServletContext()
                    .getAttribute(ServiceRegistry.ATTR_NAME);
            if (registry != null) {
                try {
                    req.setAttribute("siteName", registry.getSettingService().getSiteName());
                    req.setAttribute("maintenanceBanner", registry.getSettingService().getMaintenanceBanner());
                    Object userObj = session.getAttribute("currentUser");
                    if (userObj instanceof User currentUser) {
                        req.setAttribute("unreadNotificationCount",
                                registry.getDashboardService().countUnreadNotifications(currentUser.getId()));
                    }
                } catch (Exception ignored) {
                    req.setAttribute("siteName", "EventFlow — Online Event Manager");
                }
            }
        }

        chain.doFilter(request, response);
    }
}
