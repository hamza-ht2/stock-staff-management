package com.example.gestionstock.services;

import com.example.gestionstock.dao.UserDAO;
import com.example.gestionstock.model.User;
import com.example.gestionstock.util.PasswordUtil;

import java.util.List;

public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate a user by username and password
     * @param username the username
     * @param password the plain text password
     * @return User object if authentication successful, null otherwise
     */
    public User authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            return null;
        }

        User user = userDAO.findByUsername(username);
        if (user != null && PasswordUtil.verify(password, user.getPasswordHash())) {
            return user;
        }
        return null;
    }

    /**
     * Find a user by username
     * @param username the username to search for
     * @return User object if found, null otherwise
     */
    public User findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        return userDAO.findByUsername(username);
    }

    /**
     * Get all users in the system
     * @return List of all users
     */
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    /**
     * Check if a username already exists
     * @param username the username to check
     * @return true if username exists, false otherwise
     */
    public boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    /**
     * Validate user role
     * @param user the user to validate
     * @param expectedRole the expected role (e.g., "ADMIN", "EMPLOYEE")
     * @return true if user has the expected role
     */
    public boolean hasRole(User user, String expectedRole) {
        return user != null && expectedRole.equalsIgnoreCase(user.getRole());
    }
}