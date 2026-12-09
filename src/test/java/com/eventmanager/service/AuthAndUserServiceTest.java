package com.eventmanager.service;

import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.SettingDao;
import com.eventmanager.dao.UserDao;
import com.eventmanager.exception.AuthenticationException;
import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.model.AgeBand;
import com.eventmanager.model.Role;
import com.eventmanager.model.SystemActivity;
import com.eventmanager.model.SystemSetting;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AuthAndUserServiceTest {

    private InMemoryUserDao userDao;
    private InMemorySettingDao settingDao;
    private AuthService authService;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userDao = new InMemoryUserDao();
        InMemoryActivityDao activityDao = new InMemoryActivityDao();
        settingDao = new InMemorySettingDao();
        SettingService settingService = new SettingService(settingDao, activityDao);
        authService = new AuthService(userDao, activityDao, settingService);
        userService = new UserService(userDao, activityDao);
    }

    @Test
    void publicRegistrationAlwaysAssignsAttendeeRoleAndHashesPassword() {
        User created = authService.registerAttendee(
                "Kiran Rao", "kiran@example.com", "Pass@1234", "Bengaluru", AgeBand.AGE_25_34);

        assertEquals(Role.ATTENDEE, created.getRole());
        assertEquals(UserStatus.ACTIVE, created.getStatus());
        assertNotEquals("Pass@1234", created.getPasswordHash());

        User authed = authService.authenticate("kiran@example.com", "Pass@1234");
        assertEquals(created.getId(), authed.getId());
    }

    @Test
    void deactivatedUserCannotSignIn() {
        User admin = userService.createUserByAdmin(
                dummyAdmin(), "Admin One", "admin1@example.com", "Admin@1234",
                Role.ADMIN, UserStatus.ACTIVE, "Delhi", AgeBand.NOT_PROVIDED);
        User org = userService.createUserByAdmin(
                admin, "Org One", "org1@example.com", "Org@12345",
                Role.ORGANIZER, UserStatus.ACTIVE, "Mumbai", AgeBand.AGE_25_34);

        userService.toggleUserStatus(admin, org.getId(), UserStatus.INACTIVE);
        assertThrows(AuthenticationException.class, () -> authService.authenticate("org1@example.com", "Org@12345"));
    }

    @Test
    void deleteOrDisableUserDeactivatesWhenDependentRecordsExist() {
        User admin = userService.createUserByAdmin(
                dummyAdmin(), "Admin", "admin@test.com", "Admin@1234",
                Role.ADMIN, UserStatus.ACTIVE, null, AgeBand.NOT_PROVIDED);
        User org = userService.createUserByAdmin(
                admin, "Org", "org@test.com", "Org@12345",
                Role.ORGANIZER, UserStatus.ACTIVE, null, AgeBand.NOT_PROVIDED);

        userDao.usersWithDeps.add(org.getId());
        String msg = userService.deleteOrDisableUser(admin, org.getId());

        assertTrue(msg.contains("safely deactivated"));
        assertEquals(UserStatus.INACTIVE, userDao.findById(org.getId()).orElseThrow().getStatus());
    }

    @Test
    void disabledPublicRegistrationBlocksSignup() {
        settingDao.upsert(new SystemSetting("allow_public_registration", "false", "Disabled"));
        assertThrows(BusinessRuleException.class, () ->
                authService.registerAttendee("Test", "test@example.com", "Pass@1234", null, AgeBand.NOT_PROVIDED));
    }

    @Test
    void legacySiteNameDisplaysJavaTitans() {
        SettingService settingService = new SettingService(settingDao, new InMemoryActivityDao());

        settingDao.upsert(new SystemSetting("site_name", "EventFlow — Online Event Manager", "Legacy name"));
        assertEquals("JavaTitans", settingService.getSiteName());
        assertEquals("JavaTitans", settingService.getSettingsMap().get("site_name"));

        settingDao.upsert(new SystemSetting("site_name", "EventFlow ÔÇö Online Event Manager", "Legacy name"));
        assertEquals("JavaTitans", settingService.getSiteName());
    }

    private User dummyAdmin() {
        User u = new User();
        u.setId(999L);
        u.setFullName("Bootstrap Admin");
        u.setRole(Role.ADMIN);
        return u;
    }

    static class InMemoryUserDao implements UserDao {
        private final Map<Long, User> store = new LinkedHashMap<>();
        private final Set<Long> usersWithDeps = new HashSet<>();
        private long seq = 1;

        @Override
        public Optional<User> findById(long id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return store.values().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public List<User> findAll(String q, Role role, UserStatus status) {
            return new ArrayList<>(store.values());
        }

        @Override
        public User create(User user) {
            user.setId(seq++);
            store.put(user.getId(), user);
            return user;
        }

        @Override
        public void update(User user) {
            store.put(user.getId(), user);
        }

        @Override
        public void updateProfile(User user) {
            store.put(user.getId(), user);
        }

        @Override
        public void updatePassword(long userId, String passwordHash) {
            store.get(userId).setPasswordHash(passwordHash);
        }

        @Override
        public void updateStatus(long userId, UserStatus status) {
            store.get(userId).setStatus(status);
        }

        @Override
        public boolean hasDependentRecords(long userId) {
            return usersWithDeps.contains(userId);
        }

        @Override
        public void deleteById(long userId) {
            store.remove(userId);
        }

        @Override
        public int countAll() {
            return store.size();
        }

        @Override
        public int countActive() {
            return (int) store.values().stream().filter(User::isActive).count();
        }
    }

    static class InMemoryActivityDao implements ActivityDao {
        final List<SystemActivity> items = new ArrayList<>();

        @Override
        public void record(SystemActivity activity) {
            items.add(activity);
        }

        @Override
        public void record(Connection conn, SystemActivity activity) {
            items.add(activity);
        }

        @Override
        public List<SystemActivity> findRecent(int limit) {
            return items;
        }
    }

    static class InMemorySettingDao implements SettingDao {
        private final Map<String, SystemSetting> map = new LinkedHashMap<>();

        @Override
        public List<SystemSetting> findAll() {
            return new ArrayList<>(map.values());
        }

        @Override
        public Optional<SystemSetting> findByKey(String key) {
            return Optional.ofNullable(map.get(key));
        }

        @Override
        public void upsert(SystemSetting setting) {
            map.put(setting.getKey(), setting);
        }
    }
}
