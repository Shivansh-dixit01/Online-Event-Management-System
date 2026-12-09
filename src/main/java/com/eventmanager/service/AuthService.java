package com.eventmanager.service;

import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.UserDao;
import com.eventmanager.exception.AuthenticationException;
import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.model.ActivityType;
import com.eventmanager.model.AgeBand;
import com.eventmanager.model.Role;
import com.eventmanager.model.SystemActivity;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;
import com.eventmanager.util.PasswordUtil;
import com.eventmanager.util.ValidationUtil;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao;
    private final ActivityDao activityDao;
    private final SettingService settingService;

    public AuthService(UserDao userDao, ActivityDao activityDao, SettingService settingService) {
        this.userDao = userDao;
        this.activityDao = activityDao;
        this.settingService = settingService;
    }

    public User authenticate(String rawEmail, String rawPassword) {
        String email = ValidationUtil.requireEmail(rawEmail);
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new AuthenticationException("Please enter your password.");
        }

        Optional<User> found = userDao.findByEmail(email);
        if (found.isEmpty()) {
            throw new AuthenticationException("Invalid email or password.");
        }

        User user = found.get();
        if (!PasswordUtil.verify(rawPassword, user.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password.");
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new AuthenticationException("Your account is currently " + user.getStatus().getLabel().toLowerCase()
                    + ". Please contact an administrator.");
        }
        return user;
    }

    /**
     * Public self-registration strictly assigns the ATTENDEE role regardless of any extra form inputs.
     */
    public User registerAttendee(String fullName, String rawEmail, String rawPassword, String city, AgeBand ageBand) {
        if (!settingService.isPublicRegistrationAllowed()) {
            throw new BusinessRuleException("Public attendee registration is currently disabled by the administrator.");
        }

        String cleanName = ValidationUtil.requireNonBlank(fullName, "Full name", 120);
        String cleanEmail = ValidationUtil.requireEmail(rawEmail);
        String cleanPass = ValidationUtil.requirePassword(rawPassword);
        String cleanCity = ValidationUtil.optionalTrimmed(city, 100, "City");

        if (userDao.findByEmail(cleanEmail).isPresent()) {
            throw new BusinessRuleException("An account with that email address already exists.");
        }

        User user = new User();
        user.setFullName(cleanName);
        user.setEmail(cleanEmail);
        user.setPasswordHash(PasswordUtil.hash(cleanPass));
        user.setRole(Role.ATTENDEE);
        user.setStatus(UserStatus.ACTIVE);
        user.setCity(cleanCity);
        user.setAgeBand(ageBand == null ? AgeBand.NOT_PROVIDED : ageBand);
        user.setNotificationsOptIn(true);

        User created = userDao.create(user);

        SystemActivity activity = new SystemActivity();
        activity.setActorId(created.getId());
        activity.setActorName(created.getFullName());
        activity.setActorRole(created.getRole().name());
        activity.setActivityType(ActivityType.USER_REGISTERED.name());
        activity.setEntityType("USER");
        activity.setEntityId(created.getId());
        activity.setSummary("New attendee registered: " + created.getFullName() + " (" + created.getEmail() + ").");
        activityDao.record(activity);

        return created;
    }
}
