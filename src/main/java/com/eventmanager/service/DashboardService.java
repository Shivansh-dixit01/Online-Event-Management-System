package com.eventmanager.service;

import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.EventDao;
import com.eventmanager.dao.NotificationDao;
import com.eventmanager.dao.PurchaseDao;
import com.eventmanager.dao.RegistrationDao;
import com.eventmanager.dao.UserDao;
import com.eventmanager.dao.WaitlistDao;
import com.eventmanager.model.AdminDashboardStats;
import com.eventmanager.model.EventSalesSummary;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.Notification;
import com.eventmanager.model.SystemActivity;

import java.util.List;
import java.util.Map;

public class DashboardService {
    private final UserDao userDao;
    private final EventDao eventDao;
    private final RegistrationDao registrationDao;
    private final PurchaseDao purchaseDao;
    private final WaitlistDao waitlistDao;
    private final NotificationDao notificationDao;
    private final ActivityDao activityDao;

    public DashboardService(
            UserDao userDao,
            EventDao eventDao,
            RegistrationDao registrationDao,
            PurchaseDao purchaseDao,
            WaitlistDao waitlistDao,
            NotificationDao notificationDao,
            ActivityDao activityDao) {
        this.userDao = userDao;
        this.eventDao = eventDao;
        this.registrationDao = registrationDao;
        this.purchaseDao = purchaseDao;
        this.waitlistDao = waitlistDao;
        this.notificationDao = notificationDao;
        this.activityDao = activityDao;
    }

    public AdminDashboardStats getAdminDashboardStats() {
        AdminDashboardStats stats = new AdminDashboardStats();
        stats.setTotalUsers(userDao.countAll());
        stats.setActiveUsers(userDao.countActive());
        stats.setTotalEvents(eventDao.countAll());

        Map<String, Integer> byStatus = eventDao.countByStatus();
        stats.setEventsByStatus(byStatus);
        stats.setPendingApprovals(byStatus.getOrDefault(EventStatus.PENDING_APPROVAL.getLabel(), 0));
        stats.setApprovedEvents(byStatus.getOrDefault(EventStatus.APPROVED.getLabel(), 0));

        stats.setTotalRegistrations(registrationDao.countConfirmedAll());
        stats.setTotalTicketsSold(purchaseDao.countTotalActiveTicketsSold());
        stats.setTotalDemoRevenue(purchaseDao.sumTotalDemoRevenue());
        stats.setActiveWaitlistCount(waitlistDao.countWaitingAll());
        stats.setTicketsSoldByEvent(purchaseDao.loadTopEventTicketSales(6));
        return stats;
    }

    public List<EventSalesSummary> getAdminEventSalesSummaries() {
        return purchaseDao.loadAdminEventSalesSummaries();
    }

    public List<SystemActivity> getRecentActivities(int limit) {
        return activityDao.findRecent(limit);
    }

    public List<Notification> getUserNotifications(long userId, int limit) {
        return notificationDao.findByUserId(userId, limit);
    }

    public int countUnreadNotifications(long userId) {
        return notificationDao.countUnreadByUserId(userId);
    }

    public void markNotificationRead(long notificationId, long userId) {
        notificationDao.markAsRead(notificationId, userId);
    }

    public void markAllNotificationsRead(long userId) {
        notificationDao.markAllAsRead(userId);
    }
}
