package com.eventmanager.filter;

import com.eventmanager.model.Role;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Enforces server-side authentication and role-based access control on protected routes.
 */
public class AuthorizationFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("currentUser");

        if (user == null || user.getStatus() != UserStatus.ACTIVE) {
            if (session != null && user != null) {
                session.invalidate();
            }
            String target = req.getRequestURI();
            if (req.getQueryString() != null) {
                target += "?" + req.getQueryString();
            }
            String encoded = URLEncoder.encode(target, StandardCharsets.UTF_8);
            resp.sendRedirect(req.getContextPath() + "/login?next=" + encoded);
            return;
        }

        String path = req.getRequestURI().substring(req.getContextPath().length());
        Role requiredRole = resolveRequiredRole(path);
        if (requiredRole != null && user.getRole() != requiredRole) {
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorMessage", "Access denied. This section is restricted to " + requiredRole.getDisplayName() + " accounts.");
            req.getRequestDispatcher("/WEB-INF/jsp/error/403.jsp").forward(req, resp);
            return;
        }

        chain.doFilter(request, response);
    }

    private Role resolveRequiredRole(String path) {
        if (path.startsWith("/admin/")) {
            return Role.ADMIN;
        }
        if (path.startsWith("/organizer/")) {
            return Role.ORGANIZER;
        }
        if (path.startsWith("/attendee/")) {
            return Role.ATTENDEE;
        }
        return null;
    }
}
