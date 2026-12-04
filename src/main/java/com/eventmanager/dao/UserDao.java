package com.eventmanager.dao;

import com.eventmanager.model.Role;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    Optional<User> findById(long id);
    Optional<User> findByEmail(String email);
    List<User> findAll(String searchQuery, Role roleFilter, UserStatus statusFilter);
    User create(User user);
    void update(User user);
    void updateProfile(User user);
    void updatePassword(long userId, String passwordHash);
    void updateStatus(long userId, UserStatus status);
    boolean hasDependentRecords(long userId);
    void deleteById(long userId);
    int countAll();
    int countActive();
}
