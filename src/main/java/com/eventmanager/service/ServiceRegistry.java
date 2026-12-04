package com.eventmanager.service;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.config.JdbcTransactionManager;
import com.eventmanager.config.MySqlConnectionProvider;
import com.eventmanager.config.TransactionManager;
import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.EventDao;
import com.eventmanager.dao.NotificationDao;
import com.eventmanager.dao.PurchaseDao;
import com.eventmanager.dao.RegistrationDao;
import com.eventmanager.dao.SettingDao;
import com.eventmanager.dao.TicketTypeDao;
import com.eventmanager.dao.UserDao;
import com.eventmanager.dao.WaitlistDao;
import com.eventmanager.dao.jdbc.JdbcActivityDao;
import com.eventmanager.dao.jdbc.JdbcEventDao;
import com.eventmanager.dao.jdbc.JdbcNotificationDao;
import com.eventmanager.dao.jdbc.JdbcPurchaseDao;
import com.eventmanager.dao.jdbc.JdbcRegistrationDao;
import com.eventmanager.dao.jdbc.JdbcSettingDao;
import com.eventmanager.dao.jdbc.JdbcTicketTypeDao;
import com.eventmanager.dao.jdbc.JdbcUserDao;
import com.eventmanager.dao.jdbc.JdbcWaitlistDao;

/**
 * Lightweight dependency wiring registry stored in ServletContext at application startup.
 */
public class ServiceRegistry {
    public static final String ATTR_NAME = "serviceRegistry";

    private final SettingService settingService;
    private final AuthService authService;
    private final UserService userService;
    private final EventService eventService;
    private final TicketingAndWaitlistService ticketingService;
    private final DashboardService dashboardService;

    public ServiceRegistry() {
        this(new MySqlConnectionProvider());
    }

    public ServiceRegistry(ConnectionProvider connectionProvider) {
        TransactionManager txManager = new JdbcTransactionManager(connectionProvider);
        UserDao userDao = new JdbcUserDao(connectionProvider);
        EventDao eventDao = new JdbcEventDao(connectionProvider);
        TicketTypeDao ticketTypeDao = new JdbcTicketTypeDao(connectionProvider);
        RegistrationDao registrationDao = new JdbcRegistrationDao(connectionProvider);
        PurchaseDao purchaseDao = new JdbcPurchaseDao(connectionProvider);
        NotificationDao notificationDao = new JdbcNotificationDao(connectionProvider);
        ActivityDao activityDao = new JdbcActivityDao(connectionProvider);
        SettingDao settingDao = new JdbcSettingDao(connectionProvider);
        WaitlistDao waitlistDao = new JdbcWaitlistDao(connectionProvider);

        this.settingService = new SettingService(settingDao, activityDao);
        this.authService = new AuthService(userDao, activityDao, settingService);
        this.userService = new UserService(userDao, activityDao);
        this.eventService = new EventService(
                eventDao, ticketTypeDao, registrationDao, purchaseDao, notificationDao, activityDao, waitlistDao);
        this.ticketingService = new TicketingAndWaitlistService(
                txManager, eventDao, ticketTypeDao, registrationDao, purchaseDao,
                waitlistDao, notificationDao, activityDao, settingService);
        this.dashboardService = new DashboardService(
                userDao, eventDao, registrationDao, purchaseDao, waitlistDao, notificationDao, activityDao);
    }

    public SettingService getSettingService() {
        return settingService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public UserService getUserService() {
        return userService;
    }

    public EventService getEventService() {
        return eventService;
    }

    public TicketingAndWaitlistService getTicketingService() {
        return ticketingService;
    }

    public DashboardService getDashboardService() {
        return dashboardService;
    }
}
