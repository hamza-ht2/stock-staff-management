package com.example.gestionstock.model;

import java.time.LocalDateTime;

public class Notification {
    private int id;
    private int recipientId;
    private String message;
    private String type;
    private boolean isRead;
    private LocalDateTime createdAt;

    // Default Constructor
    public Notification() {}

    // Constructor for creating new notifications (Admin side)
    public Notification(int recipientId, String message, String type) {
        this.recipientId = recipientId;
        this.message = message;
        this.type = type;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }

    // Full Constructor (DAO side)
    public Notification(int id, int recipientId, String message, String type, boolean isRead, LocalDateTime createdAt) {
        this.id = id;
        this.recipientId = recipientId;
        this.message = message;
        this.type = type;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    // GETTERS - JavaFX TableView uses these names to find data
    public int getId() { return id; }
    public int getRecipientId() { return recipientId; }
    public String getMessage() { return message; }
    public String getType() { return type; }
    public boolean isRead() { return isRead; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    // SETTERS
    public void setId(int id) { this.id = id; }
    public void setRecipientId(int recipientId) { this.recipientId = recipientId; }
    public void setMessage(String message) { this.message = message; }
    public void setType(String type) { this.type = type; }
    public void setRead(boolean read) { isRead = read; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}