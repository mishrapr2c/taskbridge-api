package com.taskbridge.taskbridge_api.projects.controller;

import com.taskbridge.taskbridge_api.projects.dto.CreateProjectRequest;
import com.taskbridge.taskbridge_api.projects.dto.ProjectResponse;
import com.taskbridge.taskbridge_api.projects.dto.UpdateProjectRequest;
import com.taskbridge.taskbridge_api.projects.service.ProjectService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for project resources.
 */
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private static final Logger log = LoggerFactory.getLogger(ProjectController.class);

    private final ProjectService projectService;

    /**
     * Creates a project controller.
     *
     * @param projectService project service dependency
     */
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * Creates a new project.
     *
     * @param request validated create request
     * @param organisationId tenant identifier from request header
     * @param userId acting user identifier from request header
     * @param role user role from request header
     * @return created project response
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request,
            @RequestHeader("X-Organisation-Id") String organisationId,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "USER") String role) {
        log.info("Creating project for organisation {} by user {}", organisationId, userId);
        ProjectResponse response = projectService.createProject(request, organisationId, userId, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Retrieves all projects for the current tenant and team.
     *
     * @param organisationId tenant identifier from request header
     * @param teamId optional team filter
     * @return list of project responses
     */
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects(
            @RequestHeader("X-Organisation-Id") String organisationId,
            @RequestParam(value = "teamId", required = false) String teamId) {
        log.info("Retrieving projects for organisation {}", organisationId);
        List<ProjectResponse> projects = teamId == null
                ? projectService.getProjects(organisationId)
                : projectService.getProjectsByTeam(organisationId, teamId);
        return ResponseEntity.ok(projects);
    }

    /**
     * Retrieves a project by identifier.
     *
     * @param projectId project identifier
     * @param organisationId tenant identifier from request header
     * @return project response
     */
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProject(
            @PathVariable Long projectId,
            @RequestHeader("X-Organisation-Id") String organisationId) {
        log.info("Retrieving project {} for organisation {}", projectId, organisationId);
        return ResponseEntity.ok(projectService.getProject(projectId, organisationId));
    }

    /**
     * Updates an existing project.
     *
     * @param projectId project identifier
     * @param request validated update request
     * @param organisationId tenant identifier from request header
     * @param userId acting user identifier from request header
     * @param role user role from request header
     * @return updated project response
     */
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request,
            @RequestHeader("X-Organisation-Id") String organisationId,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "USER") String role) {
        log.info("Updating project {} for organisation {}", projectId, organisationId);
        return ResponseEntity.ok(projectService.updateProject(projectId, request, organisationId, userId, role));
    }

    /**
     * Deletes a project.
     *
     * @param projectId project identifier
     * @param organisationId tenant identifier from request header
     * @param userId acting user identifier from request header
     * @param role user role from request header
     * @return empty response
     */
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId,
            @RequestHeader("X-Organisation-Id") String organisationId,
            @RequestHeader("X-User-Id") String userId,
            @RequestHeader(value = "X-User-Role", defaultValue = "USER") String role) {
        log.info("Deleting project {} for organisation {}", projectId, organisationId);
        projectService.deleteProject(projectId, organisationId, userId, role);
        return ResponseEntity.noContent().build();
    }
}
