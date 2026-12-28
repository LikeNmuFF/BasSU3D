package com.dormease.service;

import com.dormease.model.User;
import com.dormease.repository.UserRepository;
import com.dormease.util.PasswordUtil;

import java.util.List;

/**
 * Handles authentication, session tracking, and Admin-only user management.
 */
public class AuthService {
    private final UserRepository userRepo;
    private User currentUser;

    public AuthService(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        User user = userRepo.findByUsername(username.trim());
        if (user == null || !user.isActive() || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new SecurityException("Invalid username or password.");
        }
        this.currentUser = user;
        return user;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public void requireAuthenticated() {
        if (currentUser == null) {
            throw new SecurityException("Please sign in first.");
        }
    }

    public void requireAdmin() {
        requireAuthenticated();
        if (!currentUser.isAdmin()) {
            throw new SecurityException("Administrator access is required for this action.");
        }
    }

    public List<User> getAllUsers() {
        requireAdmin();
        return userRepo.findAll();
    }

    public User createUser(String username, String password, String fullName, String role) {
        requireAdmin();
        String cleanUser = username == null ? "" : username.trim();
        String cleanName = fullName == null ? "" : fullName.trim();
        if (cleanUser.isEmpty() || cleanName.isEmpty()) {
            throw new IllegalArgumentException("Username and full name are required.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (userRepo.findByUsername(cleanUser) != null) {
            throw new IllegalArgumentException("Username '" + cleanUser + "' already exists.");
        }
        String validRole = User.ROLE_ADMIN.equalsIgnoreCase(role) ? User.ROLE_ADMIN : User.ROLE_CARETAKER;
        List<User> users = userRepo.findAll();
        String nextId = nextId(users);
        User created = new User(nextId, cleanUser, PasswordUtil.hashPassword(password), cleanName, validRole, true);
        users.add(created);
        userRepo.saveAll(users);
        return created;
    }

    public void resetPassword(String userId, String newPassword) {
        requireAdmin();
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        List<User> users = userRepo.findAll();
        for (User u : users) {
            if (u.getId().equals(userId)) {
                u.setPasswordHash(PasswordUtil.hashPassword(newPassword));
                userRepo.saveAll(users);
                return;
            }
        }
        throw new IllegalArgumentException("User not found: " + userId);
    }

    public void setUserActive(String userId, boolean active) {
        requireAdmin();
        if (currentUser.getId().equals(userId) && !active) {
            throw new IllegalArgumentException("You cannot deactivate your own active account.");
        }
        List<User> users = userRepo.findAll();
        for (User u : users) {
            if (u.getId().equals(userId)) {
                u.setActive(active);
                userRepo.saveAll(users);
                return;
            }
        }
        throw new IllegalArgumentException("User not found: " + userId);
    }

    private String nextId(List<User> users) {
        int max = 0;
        for (User u : users) {
            if (u.getId().startsWith("U-")) {
                try {
                    max = Math.max(max, Integer.parseInt(u.getId().substring(2)));
                } catch (NumberFormatException ignored) {}
            }
        }
        return String.format("U-%03d", max + 1);
    }
}
