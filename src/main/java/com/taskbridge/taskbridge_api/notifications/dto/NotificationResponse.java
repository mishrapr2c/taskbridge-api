package com.taskbridge.taskbridge_api.notifications.dto;

import com.taskbridge.taskbridge_api.notifications.entity.Notification;

import java.time.Instant;

/**
 * Response payload for notifications.
 */
public class NotificationResponse {

    private Long id;
    private String recipientUserId;
    private String eventType;
    private Long projectId;
    private String message;
    private boolean readStatus;
    private Instant createdAt;

    public static NotificationResponse from(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setRecipientUserId(notification.getRecipientUserId());
        response.setEventType(notification.getEventType());
        response.setProjectId(notification.getProjectId());
        response.setMessage(notification.getMessage());
        response.setReadStatus(notification.isReadStatus());
        response.setCreatedAt(notification.getCreatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRecipientUserId() {
        return recipientUserId;
    }

    public void setRecipientUserId(String recipientUserId) {
        this.recipientUserId = recipientUserId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isReadStatus() {
        return readStatus;
    }

    public void setReadStatus(boolean readStatus) {
        this.readStatus = readStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
