package com.taskbridge.taskbridge_api.projects.service;

import com.taskbridge.taskbridge_api.notifications.repository.AuditEntryRepository;
import com.taskbridge.taskbridge_api.notifications.repository.NotificationRepository;
import com.taskbridge.taskbridge_api.projects.dto.CreateProjectRequest;
import com.taskbridge.taskbridge_api.projects.dto.ProjectResponse;
import com.taskbridge.taskbridge_api.projects.dto.UpdateProjectRequest;
import com.taskbridge.taskbridge_api.projects.entity.ProjectStatus;
import com.taskbridge.taskbridge_api.projects.repository.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ProjectServiceTest {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private AuditEntryRepository auditEntryRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Test
    void shouldCreateUpdateGetAndDeleteProjects() {
        CreateProjectRequest createRequest = new CreateProjectRequest();
        createRequest.setName("TaskBridge API");
        createRequest.setDescription("Build the backend");
        createRequest.setTeamId("team-alpha");
        createRequest.setStatus(ProjectStatus.PENDING);

        ProjectResponse created = projectService.createProject(createRequest, "org-1", "user-1", "ADMIN");

        assertThat(created.getId()).isNotNull();
        assertThat(created.getStatus()).isEqualTo(ProjectStatus.PENDING);
        assertThat(created.getOrganisationId()).isEqualTo("org-1");

        UpdateProjectRequest updateRequest = new UpdateProjectRequest();
        updateRequest.setStatus(ProjectStatus.IN_PROGRESS);
        updateRequest.setDescription("Build the backend and APIs");
        updateRequest.setTeamId("team-alpha");
        updateRequest.setName("TaskBridge API");

        ProjectResponse updated = projectService.updateProject(created.getId(), updateRequest, "org-1", "user-1", "ADMIN");
        assertThat(updated.getStatus()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(updated.getDescription()).isEqualTo("Build the backend and APIs");

        List<ProjectResponse> byTeam = projectService.getProjectsByTeam("org-1", "team-alpha");
        assertThat(byTeam).hasSize(1);
        assertThat(byTeam.get(0).getName()).isEqualTo("TaskBridge API");

        assertThat(auditEntryRepository.findAll()).hasSizeGreaterThan(0);
        assertThat(notificationRepository.findByRecipientUserId("user-1")).isNotEmpty();

        projectService.deleteProject(created.getId(), "org-1", "user-1", "ADMIN");
        assertThat(projectRepository.findById(created.getId())).isEmpty();
    }
}
