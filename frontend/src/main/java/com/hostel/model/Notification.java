package com.hostel.model;

public class Notification {
    private String _id;
    private String title;
    private String message;
    private String type;
    private boolean isRead;
    private String createdAt;
    private String broadcastId;
    private int recipients;
    private int unreadRecipients;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getBroadcastId() { return broadcastId; }
    public void setBroadcastId(String broadcastId) { this.broadcastId = broadcastId; }
    public int getRecipients() { return recipients; }
    public void setRecipients(int recipients) { this.recipients = recipients; }
    public int getUnreadRecipients() { return unreadRecipients; }
    public void setUnreadRecipients(int unreadRecipients) { this.unreadRecipients = unreadRecipients; }

    @Override
    public String toString() {
        return (isRead ? "" : "● NEW  ") + title + "\n" + message + "\n" + createdAt;
    }
}
