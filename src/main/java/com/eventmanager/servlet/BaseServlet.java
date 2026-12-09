package com.eventmanager.servlet;

import com.eventmanager.exception.AppException;
import com.eventmanager.model.User;
import com.eventmanager.service.ServiceRegistry;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    protected ServiceRegistry services() {
        return (ServiceRegistry) getServletContext().getAttribute(ServiceRegistry.ATTR_NAME);
    }

    protected User currentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (User) session.getAttribute("currentUser");
    }

    protected void refreshSessionUser(HttpServletRequest req, User updated) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.setAttribute("currentUser", updated);
        }
    }

    protected void setFlashSuccess(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute("flashSuccess", message);
    }

    protected void setFlashError(HttpServletRequest req, String message) {
        req.getSession(true).setAttribute("flashError", message);
    }

    protected void forward(HttpServletRequest req, HttpServletResponse resp, String jspPath)
            throws ServletException, IOException {
        consumeFlash(req);
        req.getRequestDispatcher("/WEB-INF/jsp/" + jspPath).forward(req, resp);
    }

    protected void redirect(HttpServletRequest req, HttpServletResponse resp, String appRelativePath)
            throws IOException {
        resp.sendRedirect(req.getContextPath() + appRelativePath);
    }

    protected void consumeFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object ok = session.getAttribute("flashSuccess");
        if (ok != null) {
            req.setAttribute("flashSuccess", ok);
            session.removeAttribute("flashSuccess");
        }
        Object err = session.getAttribute("flashError");
        if (err != null) {
            req.setAttribute("flashError", err);
            session.removeAttribute("flashError");
        }
    }

    protected void handleActionError(
            HttpServletRequest req,
            HttpServletResponse resp,
            Exception ex,
            String redirectPath) throws IOException {
        if (ex instanceof AppException appEx) {
            setFlashError(req, appEx.getMessage());
        } else {
            setFlashError(req, "An unexpected error occurred while processing your request.");
        }
        redirect(req, resp, redirectPath);
    }
}
