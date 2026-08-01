package com.taskbridge.taskbridge_api.projects.dto;

import com.taskbridge.taskbridge_api.projects.entity.ProjectStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request payload used to update an existing project.
 */
public class UpdateProjectRequest {

    @NotBlank(message = "Project name is required")
    @Size(max = 255, message = "Project name must be at most 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @NotBlank(message = "Team identifier is required")
    @Size(max = 100, message = "Team identifier must be at most 100 characters")
    private String teamId;

    @NotNull(message = "Project status is required")
    private ProjectStatus status;

    /**
     * Returns the updated project name.
     *
     * @return project name
     */
    /**
     * Returns the updated project name.
     *
     * @return project name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the updated project name.
     *
     * @param name project name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the updated project description.
     *
     * @return project description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the updated project description.
     *
     * @param description project description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the updated team identifier.
     *
     * @return team identifier
     */
    public String getTeamId() {
        return teamId;
    }

    /**
     * Sets the updated team identifier.
     *
     * @param teamId team identifier
     */
    public void setTeamId(String teamId) {
        this.teamId = teamId;
    }

    /**
     * Returns the updated project status.
     *
     * @return project status
     */
    public ProjectStatus getStatus() {
        return status;
    }

    /**
     * Sets the updated project status.
     *
     * @param status project status
     */
    public void setStatus(ProjectStatus status) {
        this.status = status;
    }
}
