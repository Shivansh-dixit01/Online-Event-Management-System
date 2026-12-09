package com.eventmanager.listener;

import com.eventmanager.service.ServiceRegistry;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServiceRegistry registry = new ServiceRegistry();
        sce.getServletContext().setAttribute(ServiceRegistry.ATTR_NAME, registry);
    }
}
