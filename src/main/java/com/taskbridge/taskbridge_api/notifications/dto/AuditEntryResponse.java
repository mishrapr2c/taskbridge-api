package com.taskbridge.taskbridge_api.notifications.dto;

import com.taskbridge.taskbridge_api.notifications.entity.AuditEntry;

import java.time.Instant;

/**
 * Response payload for audit entries.
 */
public class AuditEntryResponse {

    private Long id;
    private String eventType;
    private String entityType;
    private Long entityId;
    private String actorUserId;
    private String organisationId;
    private String previousState;
    private String newState;
    private Instant timestamp;

    public static AuditEntryResponse from(AuditEntry entry) {
        AuditEntryResponse response = new AuditEntryResponse();
        response.setId(entry.getId());
        response.setEventType(entry.getEventType());
        response.setEntityType(entry.getEntityType());
        response.setEntityId(entry.getEntityId());
        response.setActorUserId(entry.getActorUserId());
        response.setOrganisationId(entry.getOrganisationId());
        response.setPreviousState(entry.getPreviousState());
        response.setNewState(entry.getNewState());
        response.setTimestamp(entry.getTimestamp());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getEntityType() {
        return entityType;
    }

    public void setEntityType(String entityType) {
        this.entityType = entityType;
    }

    public Long getEntityId() {
        return entityId;
    }

    public void setEntityId(Long entityId) {
        this.entityId = entityId;
    }

    public String getActorUserId() {
        return actorUserId;
    }

    public void setActorUserId(String actorUserId) {
        this.actorUserId = actorUserId;
    }

    public String getOrganisationId() {
        return organisationId;
    }

    public void setOrganisationId(String organisationId) {
        this.organisationId = organisationId;
    }

    public String getPreviousState() {
        return previousState;
    }

    public void setPreviousState(String previousState) {
        this.previousState = previousState;
    }

    public String getNewState() {
        return newState;
    }

    public void setNewState(String newState) {
        this.newState = newState;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }
}
