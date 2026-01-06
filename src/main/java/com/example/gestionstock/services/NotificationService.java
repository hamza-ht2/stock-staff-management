package com.example.gestionstock.services;

import com.example.gestionstock.dao.NotificationDAO;
import com.example.gestionstock.model.Notification;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NotificationService {

    private final NotificationDAO notificationDAO;

    // Notification types as constants for consistency
    public static final String TYPE_INFO = "INFO";
    public static final String TYPE_WARNING = "WARNING";
    public static final String TYPE_ERROR = "ERROR";
    public static final String TYPE_SUCCESS = "SUCCESS";
    public static final String TYPE_ALERT = "ALERT";

    public NotificationService() {
        this.notificationDAO = new NotificationDAO();
    }

    /**
     * Create a new notification
     * @param notification the notification to create
     * @return true if created successfully, false otherwise
     */
    public boolean createNotification(Notification notification) {
        if (!validateNotification(notification)) {
            return false;
        }

        try {
            notificationDAO.createNotification(notification);
            return true;
        } catch (Exception e) {
            System.err.println("Error creating notification: " + e.getMessage());
            return false;
        }
    }

    /**
     * Create a notification with specific parameters
     * @param recipientId the user ID to receive the notification
     * @param message the notification message
     * @param type the notification type
     * @return true if created successfully
     */
    public boolean createNotification(int recipientId, String message, String type) {
        Notification notification = new Notification();
        notification.setRecipientId(recipientId);
        notification.setMessage(message);
        notification.setType(type);
        notification.setRead(false);

        return createNotification(notification);
    }

    /**
     * Get all notifications for a specific user
     * @param userId the user ID
     * @return List of notifications for the user
     */
    public List<Notification> getUserNotifications(int userId) {
        if (userId <= 0) {
            System.err.println("Invalid user ID");
            return new ArrayList<>();
        }
        return notificationDAO.getAllByRecipient(userId);
    }

    /**
     * Get unread notifications for a specific user
     * @param userId the user ID
     * @return List of unread notifications
     */
    public List<Notification> getUnreadNotifications(int userId) {
        return getUserNotifications(userId).stream()
                .filter(n -> !n.isRead())
                .collect(Collectors.toList());
    }

    /**
     * Get read notifications for a specific user
     * @param userId the user ID
     * @return List of read notifications
     */
    public List<Notification> getReadNotifications(int userId) {
        return getUserNotifications(userId).stream()
                .filter(Notification::isRead)
                .collect(Collectors.toList());
    }

    /**
     * Get notifications by type for a specific user
     * @param userId the user ID
     * @param type the notification type
     * @return List of notifications of the specified type
     */
    public List<Notification> getNotificationsByType(int userId, String type) {
        if (type == null || type.trim().isEmpty()) {
            return getUserNotifications(userId);
        }

        return getUserNotifications(userId).stream()
                .filter(n -> type.equalsIgnoreCase(n.getType()))
                .collect(Collectors.toList());
    }

    /**
     * Get count of unread notifications for a user
     * @param userId the user ID
     * @return count of unread notifications
     */
    public int getUnreadCount(int userId) {
        return (int) getUserNotifications(userId).stream()
                .filter(n -> !n.isRead())
                .count();
    }

    /**
     * Notify low stock for a product
     * @param recipientId the user to notify
     * @param productName the product name
     * @param currentStock the current stock level
     * @return true if notification created successfully
     */
    public boolean notifyLowStock(int recipientId, String productName, int currentStock) {
        String message = String.format("Low stock alert: %s has only %d units remaining",
                productName, currentStock);
        return createNotification(recipientId, message, TYPE_WARNING);
    }

    /**
     * Notify out of stock for a product
     * @param recipientId the user to notify
     * @param productName the product name
     * @return true if notification created successfully
     */
    public boolean notifyOutOfStock(int recipientId, String productName) {
        String message = String.format("Out of stock: %s is currently unavailable", productName);
        return createNotification(recipientId, message, TYPE_ERROR);
    }

    /**
     * Notify product added successfully
     * @param recipientId the user to notify
     * @param productName the product name
     * @return true if notification created successfully
     */
    public boolean notifyProductAdded(int recipientId, String productName) {
        String message = String.format("Product added successfully: %s", productName);
        return createNotification(recipientId, message, TYPE_SUCCESS);
    }

    /**
     * Notify product updated successfully
     * @param recipientId the user to notify
     * @param productName the product name
     * @return true if notification created successfully
     */
    public boolean notifyProductUpdated(int recipientId, String productName) {
        String message = String.format("Product updated successfully: %s", productName);
        return createNotification(recipientId, message, TYPE_INFO);
    }

    /**
     * Send a general notification to a user
     * @param recipientId the user to notify
     * @param message the message
     * @return true if notification created successfully
     */
    public boolean sendNotification(int recipientId, String message) {
        return createNotification(recipientId, message, TYPE_INFO);
    }

    /**
     * Validate notification data
     * @param notification the notification to validate
     * @return true if valid, false otherwise
     */
    private boolean validateNotification(Notification notification) {
        if (notification == null) {
            System.err.println("Notification cannot be null");
            return false;
        }

        if (notification.getRecipientId() <= 0) {
            System.err.println("Valid recipient ID is required");
            return false;
        }

        if (notification.getMessage() == null || notification.getMessage().trim().isEmpty()) {
            System.err.println("Notification message is required");
            return false;
        }

        if (notification.getMessage().trim().length() < 5) {
            System.err.println("Notification message must be at least 5 characters");
            return false;
        }

        if (notification.getType() == null || notification.getType().trim().isEmpty()) {
            System.err.println("Notification type is required");
            return false;
        }

        return true;
    }
}