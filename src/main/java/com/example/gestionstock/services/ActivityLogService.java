package com.example.gestionstock.services;

import com.example.gestionstock.dao.ActivityLogDAO;
import com.example.gestionstock.model.ActivityLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class ActivityLogService {

    private final ActivityLogDAO activityLogDAO;

    // Action types as constants
    public static final String ACTION_CREATE = "CREATE";
    public static final String ACTION_UPDATE = "UPDATE";
    public static final String ACTION_DELETE = "DELETE";
    public static final String ACTION_VIEW = "VIEW";
    public static final String ACTION_LOGIN = "LOGIN";
    public static final String ACTION_LOGOUT = "LOGOUT";
    public static final String ACTION_EXPORT = "EXPORT";

    // Target types as constants
    public static final String TARGET_PRODUCT = "PRODUCT";
    public static final String TARGET_EMPLOYEE = "EMPLOYEE";
    public static final String TARGET_USER = "USER";
    public static final String TARGET_CATEGORY = "CATEGORY";
    public static final String TARGET_SYSTEM = "SYSTEM";

    public ActivityLogService() {
        this.activityLogDAO = new ActivityLogDAO();
    }

    /**
     * Log an activity
     * @param userId the user performing the action
     * @param action the action performed
     * @param targetType the type of target
     * @param targetId the ID of the target
     * @param details additional details about the action
     */
    public void logActivity(int userId, String action, String targetType, int targetId, String details) {
        if (userId <= 0) {
            System.err.println("Invalid user ID for activity log");
            return;
        }

        if (action == null || action.trim().isEmpty()) {
            System.err.println("Action is required for activity log");
            return;
        }

        if (targetType == null || targetType.trim().isEmpty()) {
            System.err.println("Target type is required for activity log");
            return;
        }

        activityLogDAO.log(userId, action, targetType, targetId, details);
    }

    /**
     * Get all activity logs
     * @return List of all activity logs
     */
    public List<ActivityLog> getAllLogs() {
        return activityLogDAO.findAll();
    }

    /**
     * Get activity logs for a specific user
     * @param userId the user ID
     * @return List of activity logs for the user
     */
    public List<ActivityLog> getLogsByUser(int userId) {
        return getAllLogs().stream()
                .filter(log -> log.getUserId() == userId)
                .collect(Collectors.toList());
    }

    /**
     * Get activity logs by action type
     * @param action the action type
     * @return List of activity logs with the specified action
     */
    public List<ActivityLog> getLogsByAction(String action) {
        if (action == null || action.trim().isEmpty()) {
            return getAllLogs();
        }

        return getAllLogs().stream()
                .filter(log -> action.equalsIgnoreCase(log.getAction()))
                .collect(Collectors.toList());
    }

    /**
     * Get activity logs by target type
     * @param targetType the target type
     * @return List of activity logs for the specified target type
     */
    public List<ActivityLog> getLogsByTargetType(String targetType) {
        if (targetType == null || targetType.trim().isEmpty()) {
            return getAllLogs();
        }

        return getAllLogs().stream()
                .filter(log -> targetType.equalsIgnoreCase(log.getTargetType()))
                .collect(Collectors.toList());
    }

    /**
     * Get activity logs for a specific target
     * @param targetType the target type
     * @param targetId the target ID
     * @return List of activity logs for the specific target
     */
    public List<ActivityLog> getLogsByTarget(String targetType, int targetId) {
        return getAllLogs().stream()
                .filter(log -> targetType.equalsIgnoreCase(log.getTargetType())
                        && log.getTargetId() == targetId)
                .collect(Collectors.toList());
    }

    /**
     * Get recent activity logs (within the last N hours)
     * @param hours number of hours to look back
     * @return List of recent activity logs
     */
    public List<ActivityLog> getRecentLogs(int hours) {
        if (hours <= 0) {
            return getAllLogs();
        }

        LocalDateTime cutoff = LocalDateTime.now().minusHours(hours);
        return getAllLogs().stream()
                .filter(log -> log.getCreatedAt() != null && log.getCreatedAt().isAfter(cutoff))
                .collect(Collectors.toList());
    }

    /**
     * Get activity logs within a date range
     * @param start start date/time
     * @param end end date/time
     * @return List of activity logs within the range
     */
    public List<ActivityLog> getLogsByDateRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            return getAllLogs();
        }

        return getAllLogs().stream()
                .filter(log -> log.getCreatedAt() != null
                        && !log.getCreatedAt().isBefore(start)
                        && !log.getCreatedAt().isAfter(end))
                .collect(Collectors.toList());
    }

    // Convenience methods for common logging scenarios

    /**
     * Log product creation
     */
    public void logProductCreated(int userId, int productId, String productName) {
        String details = String.format("Created product: %s", productName);
        logActivity(userId, ACTION_CREATE, TARGET_PRODUCT, productId, details);
    }

    /**
     * Log product update
     */
    public void logProductUpdated(int userId, int productId, String productName) {
        String details = String.format("Updated product: %s", productName);
        logActivity(userId, ACTION_UPDATE, TARGET_PRODUCT, productId, details);
    }

    /**
     * Log product deletion
     */
    public void logProductDeleted(int userId, int productId, String productName) {
        String details = String.format("Deleted product: %s", productName);
        logActivity(userId, ACTION_DELETE, TARGET_PRODUCT, productId, details);
    }

    /**
     * Log employee creation
     */
    public void logEmployeeCreated(int userId, int employeeId, String employeeName) {
        String details = String.format("Created employee: %s", employeeName);
        logActivity(userId, ACTION_CREATE, TARGET_EMPLOYEE, employeeId, details);
    }

    /**
     * Log employee update
     */
    public void logEmployeeUpdated(int userId, int employeeId, String employeeName) {
        String details = String.format("Updated employee: %s", employeeName);
        logActivity(userId, ACTION_UPDATE, TARGET_EMPLOYEE, employeeId, details);
    }

    /**
     * Log employee deletion
     */
    public void logEmployeeDeleted(int userId, int employeeId, String employeeName) {
        String details = String.format("Deleted employee: %s", employeeName);
        logActivity(userId, ACTION_DELETE, TARGET_EMPLOYEE, employeeId, details);
    }

    /**
     * Log user login
     */
    public void logUserLogin(int userId, String username) {
        String details = String.format("User %s logged in", username);
        logActivity(userId, ACTION_LOGIN, TARGET_SYSTEM, userId, details);
    }

    /**
     * Log user logout
     */
    public void logUserLogout(int userId, String username) {
        String details = String.format("User %s logged out", username);
        logActivity(userId, ACTION_LOGOUT, TARGET_SYSTEM, userId, details);
    }

    /**
     * Log data export
     */
    public void logDataExport(int userId, String exportType) {
        String details = String.format("Exported data: %s", exportType);
        logActivity(userId, ACTION_EXPORT, TARGET_SYSTEM, 0, details);
    }

    /**
     * Get activity statistics for a user
     * @param userId the user ID
     * @return count of activities by the user
     */
    public long getUserActivityCount(int userId) {
        return getLogsByUser(userId).size();
    }

    /**
     * Get most active users (by activity count)
     * @param limit number of users to return
     * @return List of user IDs sorted by activity count
     */
    public List<Integer> getMostActiveUsers(int limit) {
        return getAllLogs().stream()
                .collect(Collectors.groupingBy(ActivityLog::getUserId, Collectors.counting()))
                .entrySet().stream()
                .sorted((e1, e2) -> Long.compare(e2.getValue(), e1.getValue()))
                .limit(limit)
                .map(entry -> entry.getKey())
                .collect(Collectors.toList());
    }
}