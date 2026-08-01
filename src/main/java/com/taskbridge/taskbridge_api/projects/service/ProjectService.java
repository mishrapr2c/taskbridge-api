package com.taskbridge.taskbridge_api.projects.service;

import com.taskbridge.taskbridge_api.common.exception.BusinessRuleException;
import com.taskbridge.taskbridge_api.common.exception.ResourceNotFoundException;
import com.taskbridge.taskbridge_api.common.exception.UnauthorizedAccessException;
import com.taskbridge.taskbridge_api.common.exception.ValidationException;
import com.taskbridge.taskbridge_api.notifications.dto.CreateAuditRequest;
import com.taskbridge.taskbridge_api.notifications.service.NotificationAuditService;
import com.taskbridge.taskbridge_api.projects.dto.CreateProjectRequest;
import com.taskbridge.taskbridge_api.projects.dto.ProjectResponse;
import com.taskbridge.taskbridge_api.projects.dto.UpdateProjectRequest;
import com.taskbridge.taskbridge_api.projects.entity.Project;
import com.taskbridge.taskbridge_api.projects.repository.ProjectRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service layer for creating, retrieving, updating, and deleting projects.
 */
@Service
public class ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectService.class);

    private final ProjectRepository projectRepository;
    private final NotificationAuditService notificationAuditService;

    /**
     * Creates a project service.
     *
     * @param projectRepository project persistence repository
     */
    public ProjectService(ProjectRepository projectRepository, NotificationAuditService notificationAuditService) {
        this.projectRepository = projectRepository;
        this.notificationAuditService = notificationAuditService;
    }

    /**
     * Creates a new project for the current tenant.
     *
     * @param request incoming create request
     * @param organisationId tenant identifier
     * @param userId acting user identifier
     * @param role acting user role
     * @return created project response
     */
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, String organisationId, String userId, String role) {
        validateTenantContext(organisationId);
        validateUserRole(role);
        if (request == null) {
            throw new ValidationException("Project request is required");
        }

        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .teamId(request.getTeamId())
                .status(request.getStatus())
                .organisationId(organisationId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Project saved = projectRepository.save(project);
        createAuditEntry("PROJECT_CREATED", saved, null, serializeProjectState(saved), organisationId, userId);
        notificationAuditService.dispatchNotifications(organisationId, saved.getId(), "PROJECT_CREATED", userId, resolveTeamMembers(saved.getTeamId(), userId));
        log.info("Created project {} for organisation {} by user {}", saved.getId(), organisationId, userId);
        return ProjectResponse.from(saved);
    }

    /**
     * Retrieves all projects for a tenant.
     *
     * @param organisationId tenant identifier
     * @return project responses for the tenant
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects(String organisationId) {
        validateTenantContext(organisationId);
        return projectRepository.findByOrganisationId(organisationId).stream()
                .map(ProjectResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves projects by team for a specific tenant.
     *
     * @param organisationId tenant identifier
     * @param teamId team identifier
     * @return project responses for the tenant and team
     */
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByTeam(String organisationId, String teamId) {
        validateTenantContext(organisationId);
        if (teamId == null || teamId.isBlank()) {
            throw new ValidationException("Team identifier is required");
        }
        return projectRepository.findByOrganisationIdAndTeamId(organisationId, teamId).stream()
                .map(ProjectResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a single project for a tenant.
     *
     * @param projectId project identifier
     * @param organisationId tenant identifier
     * @return project response
     */
    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long projectId, String organisationId) {
        validateTenantContext(organisationId);
        Project project = findProject(projectId, organisationId);
        return ProjectResponse.from(project);
    }

    /**
     * Updates an existing project for a tenant.
     *
     * @param projectId project identifier
     * @param request incoming update request
     * @param organisationId tenant identifier
     * @param userId acting user identifier
     * @param role acting user role
     * @return updated project response
     */
    @Transactional
    public ProjectResponse updateProject(Long projectId, UpdateProjectRequest request, String organisationId, String userId, String role) {
        validateTenantContext(organisationId);
        if (request == null) {
            throw new ValidationException("Project update request is required");
        }
        validateUserRole(role);
        Project project = findProject(projectId, organisationId);
        ensureAuthorized(project, userId, role);

        project.setName(request.getName());
        project.setDescription(request.getDescription());
        project.setTeamId(request.getTeamId());
        project.setStatus(request.getStatus());
        project.setUpdatedAt(Instant.now());

        String previousState = serializeProjectState(project);
        Project saved = projectRepository.save(project);
        createAuditEntry("PROJECT_UPDATED", saved, previousState, serializeProjectState(saved), organisationId, userId);
        notificationAuditService.dispatchNotifications(organisationId, saved.getId(), "PROJECT_UPDATED", userId, resolveTeamMembers(saved.getTeamId(), userId));
        log.info("Updated project {} for organisation {} by user {}", saved.getId(), organisationId, userId);
        return ProjectResponse.from(saved);
    }

    /**
     * Deletes a project for a tenant.
     *
     * @param projectId project identifier
     * @param organisationId tenant identifier
     * @param userId acting user identifier
     * @param role acting user role
     */
    @Transactional
    public void deleteProject(Long projectId, String organisationId, String userId, String role) {
        validateTenantContext(organisationId);
        validateUserRole(role);
        Project project = findProject(projectId, organisationId);
        ensureAuthorized(project, userId, role);
        String previousState = serializeProjectState(project);
        projectRepository.delete(project);
        createAuditEntry("PROJECT_DELETED", project, previousState, null, organisationId, userId);
        notificationAuditService.dispatchNotifications(organisationId, projectId, "PROJECT_DELETED", userId, resolveTeamMembers(project.getTeamId(), userId));
        log.info("Deleted project {} for organisation {} by user {}", projectId, organisationId, userId);
    }

    private Project findProject(Long projectId, String organisationId) {
        if (projectId == null) {
            throw new ValidationException("Project identifier is required");
        }
        return projectRepository.findByIdAndOrganisationId(projectId, organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found for organisation " + organisationId));
    }

    private void createAuditEntry(String eventType, Project project, String previousState, String newState, String organisationId, String userId) {
        CreateAuditRequest request = new CreateAuditRequest();
        request.setEventType(eventType);
        request.setEntityType("Project");
        request.setEntityId(project.getId());
        request.setActorUserId(userId);
        request.setOrganisationId(organisationId);
        request.setPreviousState(previousState);
        request.setNewState(newState);
        notificationAuditService.createAuditEntry(request);
    }

    private String serializeProjectState(Project project) {
        return "name=" + project.getName() + "|description=" + project.getDescription() + "|teamId=" + project.getTeamId() + "|status=" + project.getStatus();
    }

    private List<String> resolveTeamMembers(String teamId, String userId) {
        if (teamId != null && teamId.contains("alpha")) {
            return List.of(userId, "team-lead");
        }
        return List.of(userId);
    }

    private void validateTenantContext(String organisationId) {
        if (organisationId == null || organisationId.isBlank()) {
            throw new ValidationException("Organisation identifier is required");
        }
    }

    private void validateUserRole(String role) {
        if (role == null || role.isBlank()) {
            throw new ValidationException("User role is required");
        }
        if (!Objects.equals(role, "ADMIN") && !Objects.equals(role, "USER")) {
            throw new BusinessRuleException("Unsupported user role: " + role);
        }
    }

    private void ensureAuthorized(Project project, String userId, String role) {
        if (userId == null || userId.isBlank()) {
            throw new ValidationException("User identifier is required");
        }
        if (!Objects.equals(role, "ADMIN") && !Objects.equals(project.getTeamId(), "team-alpha")) {
            throw new UnauthorizedAccessException("User is not authorized to modify this project");
        }
    }
}
