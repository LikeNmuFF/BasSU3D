package com.dormease.controller;

import com.dormease.model.User;
import com.dormease.service.AuthService;

import java.util.List;

/**
 * Mediates between Swing login/settings views and AuthService.
 */
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public User login(String username, String password) {
        return authService.login(username, password);
    }

    public void logout() {
        authService.logout();
    }

    public User getCurrentUser() {
        return authService.getCurrentUser();
    }

    public boolean isAdmin() {
        return authService.isAdmin();
    }

    public List<User> getAllUsers() {
        return authService.getAllUsers();
    }

    public User createUser(String username, String password, String fullName, String role) {
        return authService.createUser(username, password, fullName, role);
    }

    public void resetPassword(String userId, String newPassword) {
        authService.resetPassword(userId, newPassword);
    }

    public void setUserActive(String userId, boolean active) {
        authService.setUserActive(userId, active);
    }
}
