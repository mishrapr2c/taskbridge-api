package com.taskbridge.taskbridge_api.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Request payload used to create an audit entry.
 */
public class CreateAuditRequest {

    @NotBlank(message = "Event type is required")
    private String eventType;

    @NotBlank(message = "Entity type is required")
    private String entityType;

    @NotNull(message = "Entity id is required")
    @Positive(message = "Entity id must be positive")
    private Long entityId;

    @NotBlank(message = "Actor user id is required")
    private String actorUserId;

    @NotBlank(message = "Organisation id is required")
    private String organisationId;

    private String previousState;

    private String newState;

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
}
