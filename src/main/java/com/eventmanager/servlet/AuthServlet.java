package com.eventmanager.servlet;

import com.eventmanager.exception.AppException;
import com.eventmanager.model.AgeBand;
import com.eventmanager.model.User;
import com.eventmanager.util.CsrfTokenUtil;
import com.eventmanager.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            redirect(req, resp, "/home");
            return;
        }
        User current = currentUser(req);
        if (current != null) {
            redirect(req, resp, current.getRole().getDashboardPath());
            return;
        }

        if ("/register".equals(path)) {
            req.setAttribute("publicRegistrationAllowed",
                    services().getSettingService().isPublicRegistrationAllowed());
            req.setAttribute("ageBands", AgeBand.values());
            forward(req, resp, "public/register.jsp");
        } else {
            req.setAttribute("next", req.getParameter("next"));
            forward(req, resp, "public/login.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        switch (path) {
            case "/login" -> handleLogin(req, resp);
            case "/register" -> handleRegister(req, resp);
            case "/logout" -> handleLogout(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String next = req.getParameter("next");

        try {
            User user = services().getAuthService().authenticate(email, password);
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = req.getSession(true);
            newSession.setAttribute("currentUser", user);
            CsrfTokenUtil.getOrCreateToken(newSession);

            if (next != null && !next.isBlank() && next.startsWith(req.getContextPath() + "/") && !next.contains("//")) {
                resp.sendRedirect(next);
                return;
            }
            redirect(req, resp, user.getRole().getDashboardPath());
        } catch (AppException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("emailValue", email);
            req.setAttribute("next", next);
            forward(req, resp, "public/login.jsp");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String city = req.getParameter("city");
        String ageBandRaw = req.getParameter("ageBand");

        try {
            if (confirmPassword == null || !confirmPassword.equals(password)) {
                throw new com.eventmanager.exception.ValidationException("Passwords do not match.");
            }
            AgeBand band = (ageBandRaw == null || ageBandRaw.isBlank())
                    ? AgeBand.NOT_PROVIDED
                    : ValidationUtil.parseEnum(AgeBand.class, ageBandRaw, "Age band");

            User created = services().getAuthService().registerAttendee(fullName, email, password, city, band);

            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", created);
            CsrfTokenUtil.getOrCreateToken(session);
            setFlashSuccess(req, "Welcome to JavaTitans, " + created.getFullName() + "! Your attendee account is ready.");
            redirect(req, resp, created.getRole().getDashboardPath());
        } catch (AppException ex) {
            req.setAttribute("error", ex.getMessage());
            req.setAttribute("fullNameValue", fullName);
            req.setAttribute("emailValue", email);
            req.setAttribute("cityValue", city);
            req.setAttribute("ageBandValue", ageBandRaw);
            req.setAttribute("publicRegistrationAllowed",
                    services().getSettingService().isPublicRegistrationAllowed());
            req.setAttribute("ageBands", AgeBand.values());
            forward(req, resp, "public/register.jsp");
        }
    }

    private void handleLogout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        setFlashSuccess(req, "You have been signed out safely.");
        redirect(req, resp, "/login");
    }
}
