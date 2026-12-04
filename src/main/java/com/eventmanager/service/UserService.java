package com.eventmanager.service;

import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.UserDao;
import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.exception.ResourceNotFoundException;
import com.eventmanager.model.ActivityType;
import com.eventmanager.model.AgeBand;
import com.eventmanager.model.Role;
import com.eventmanager.model.SystemActivity;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;
import com.eventmanager.util.PasswordUtil;
import com.eventmanager.util.ValidationUtil;

import java.util.List;

public class UserService {
    private final UserDao userDao;
    private final ActivityDao activityDao;

    public UserService(UserDao userDao, ActivityDao activityDao) {
        this.userDao = userDao;
        this.activityDao = activityDao;
    }

    public List<User> listUsers(String searchQuery, Role roleFilter, UserStatus statusFilter) {
        return userDao.findAll(searchQuery, roleFilter, statusFilter);
    }

    public User getById(long id) {
        return userDao.findById(id).orElseThrow(() -> new ResourceNotFoundException("User account not found."));
    }

    public User createUserByAdmin(
            User admin,
            String fullName,
            String rawEmail,
            String rawPassword,
            Role role,
            UserStatus status,
            String city,
            AgeBand ageBand) {
        String cleanName = ValidationUtil.requireNonBlank(fullName, "Full name", 120);
        String cleanEmail = ValidationUtil.requireEmail(rawEmail);
        String cleanPass = ValidationUtil.requirePassword(rawPassword);
        String cleanCity = ValidationUtil.optionalTrimmed(city, 100, "City");

        if (userDao.findByEmail(cleanEmail).isPresent()) {
            throw new BusinessRuleException("A user with email " + cleanEmail + " already exists.");
        }

        User user = new User();
        user.setFullName(cleanName);
        user.setEmail(cleanEmail);
        user.setPasswordHash(PasswordUtil.hash(cleanPass));
        user.setRole(role);
        user.setStatus(status);
        user.setCity(cleanCity);
        user.setAgeBand(ageBand == null ? AgeBand.NOT_PROVIDED : ageBand);
        user.setNotificationsOptIn(true);

        User created = userDao.create(user);
        logActivity(admin, ActivityType.USER_CREATED, created.getId(),
                "Created " + role.name() + " account for " + created.getFullName() + " (" + created.getEmail() + ").");
        return created;
    }

    public void updateUserByAdmin(
            User admin,
            long targetUserId,
            String fullName,
            String rawEmail,
            Role role,
            UserStatus status,
            String city,
            AgeBand ageBand,
            String optionalNewPassword) {
        User target = getById(targetUserId);
        String cleanName = ValidationUtil.requireNonBlank(fullName, "Full name", 120);
        String cleanEmail = ValidationUtil.requireEmail(rawEmail);
        String cleanCity = ValidationUtil.optionalTrimmed(city, 100, "City");

        if (target.getId().equals(admin.getId())) {
            if (role != Role.ADMIN) {
                throw new BusinessRuleException("You cannot remove your own Administrator role.");
            }
            if (status != UserStatus.ACTIVE) {
                throw new BusinessRuleException("You cannot deactivate or suspend your own active session account.");
            }
        }

        userDao.findByEmail(cleanEmail).ifPresent(existing -> {
            if (!existing.getId().equals(targetUserId)) {
                throw new BusinessRuleException("Another user already uses email " + cleanEmail + ".");
            }
        });

        target.setFullName(cleanName);
        target.setEmail(cleanEmail);
        target.setRole(role);
        target.setStatus(status);
        target.setCity(cleanCity);
        target.setAgeBand(ageBand == null ? AgeBand.NOT_PROVIDED : ageBand);
        userDao.update(target);

        if (optionalNewPassword != null && !optionalNewPassword.isEmpty()) {
            String validPwd = ValidationUtil.requirePassword(optionalNewPassword);
            userDao.updatePassword(targetUserId, PasswordUtil.hash(validPwd));
        }

        logActivity(admin, ActivityType.USER_UPDATED, targetUserId,
                "Updated user " + cleanName + " (role=" + role.name() + ", status=" + status.name() + ").");
    }

    public void toggleUserStatus(User admin, long targetUserId, UserStatus nextStatus) {
        User target = getById(targetUserId);
        if (target.getId().equals(admin.getId()) && nextStatus != UserStatus.ACTIVE) {
            throw new BusinessRuleException("You cannot deactivate your own account.");
        }
        userDao.updateStatus(targetUserId, nextStatus);
        logActivity(admin, ActivityType.USER_STATUS_CHANGED, targetUserId,
                "Changed status for " + target.getFullName() + " to " + nextStatus.name() + ".");
    }

    /**
     * Deletes a user if they have no dependent events, registrations, or purchases;
     * otherwise safely disables the account to preserve financial/event audit integrity.
     */
    public String deleteOrDisableUser(User admin, long targetUserId) {
        User target = getById(targetUserId);
        if (target.getId().equals(admin.getId())) {
            throw new BusinessRuleException("You cannot delete or disable your own administrator account.");
        }
        if (userDao.hasDependentRecords(targetUserId)) {
            userDao.updateStatus(targetUserId, UserStatus.INACTIVE);
            logActivity(admin, ActivityType.USER_STATUS_CHANGED, targetUserId,
                    "Safely deactivated " + target.getFullName() + " (retained historical event/ticket records).");
            return "User has historical event or ticket records and was safely deactivated instead of hard-deleted.";
        }
        userDao.deleteById(targetUserId);
        logActivity(admin, ActivityType.USER_UPDATED, targetUserId,
                "Deleted unused user account: " + target.getFullName() + " (" + target.getEmail() + ").");
        return "User account deleted successfully.";
    }

    public User updateOwnProfile(long userId, String fullName, String city, AgeBand ageBand, boolean notificationsOptIn) {
        User user = getById(userId);
        user.setFullName(ValidationUtil.requireNonBlank(fullName, "Full name", 120));
        user.setCity(ValidationUtil.optionalTrimmed(city, 100, "City"));
        user.setAgeBand(ageBand == null ? AgeBand.NOT_PROVIDED : ageBand);
        user.setNotificationsOptIn(notificationsOptIn);
        userDao.updateProfile(user);
        return getById(userId);
    }

    public void changeOwnPassword(long userId, String currentPassword, String newPassword) {
        User user = getById(userId);
        if (!PasswordUtil.verify(currentPassword, user.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect.");
        }
        String validated = ValidationUtil.requirePassword(newPassword);
        userDao.updatePassword(userId, PasswordUtil.hash(validated));
    }

    private void logActivity(User actor, ActivityType type, Long entityId, String summary) {
        SystemActivity activity = new SystemActivity();
        activity.setActorId(actor.getId());
        activity.setActorName(actor.getFullName());
        activity.setActorRole(actor.getRole().name());
        activity.setActivityType(type.name());
        activity.setEntityType("USER");
        activity.setEntityId(entityId);
        activity.setSummary(summary);
        activityDao.record(activity);
    }
}
