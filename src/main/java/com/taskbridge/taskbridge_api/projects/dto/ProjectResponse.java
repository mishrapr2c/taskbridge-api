package com.taskbridge.taskbridge_api.projects.dto;

import com.taskbridge.taskbridge_api.projects.entity.Project;
import com.taskbridge.taskbridge_api.projects.entity.ProjectStatus;

import java.time.Instant;

/**
 * Response payload returned for project resources.
 */
public class ProjectResponse {

    private Long id;
    private String name;
    private String description;
    private String teamId;
    private ProjectStatus status;
    private String organisationId;
    private Instant createdAt;
    private Instant updatedAt;

    /**
     * Creates a response from an entity.
     *
     * @param project source project entity
     * @return response payload
     */
    public static ProjectResponse from(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setId(project.getId());
        response.setName(project.getName());
        response.setDescription(project.getDescription());
        response.setTeamId(project.getTeamId());
        response.setStatus(project.getStatus());
        response.setOrganisationId(project.getOrganisationId());
        response.setCreatedAt(project.getCreatedAt());
        response.setUpdatedAt(project.getUpdatedAt());
        return response;
    }

    /**
     * Returns the project identifier.
     *
     * @return project identifier
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the project identifier.
     *
     * @param id project identifier
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the project name.
     *
     * @return project name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the project name.
     *
     * @param name project name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the project description.
     *
     * @return project description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the project description.
     *
     * @param description project description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the team identifier.
     *
     * @return team identifier
     */
    public String getTeamId() {
        return teamId;
    }

    /**
     * Sets the team identifier.
     *
     * @param teamId team identifier
     */
    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    /**
     * Returns the project status.
     *
     * @return project status
     */
    public ProjectStatus getStatus() {
        return status;
    }

    /**
     * Sets the project status.
     *
     * @param status project status
     */
    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    /**
     * Returns the tenant organization identifier.
     *
     * @return organization identifier
     */
    public String getOrganisationId() {
        return organisationId;
    }

    /**
     * Sets the tenant organization identifier.
     *
     * @param organisationId organization identifier
     */
    public void setOrganisationId(String organisationId) {
        this.organisationId = organisationId;
    }

    /**
     * Returns the created-at timestamp.
     *
     * @return creation timestamp
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the created-at timestamp.
     *
     * @param createdAt creation timestamp
     */
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the updated-at timestamp.
     *
     * @return update timestamp
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the updated-at timestamp.
     *
     * @param updatedAt update timestamp
     */
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
