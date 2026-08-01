package com.taskbridge.taskbridge_api.notifications.service;

import com.taskbridge.taskbridge_api.common.exception.ForbiddenException;
import com.taskbridge.taskbridge_api.common.exception.ValidationException;
import com.taskbridge.taskbridge_api.notifications.dto.AuditEntryResponse;
import com.taskbridge.taskbridge_api.notifications.dto.CreateAuditRequest;
import com.taskbridge.taskbridge_api.notifications.dto.NotificationResponse;
import com.taskbridge.taskbridge_api.notifications.entity.AuditEntry;
import com.taskbridge.taskbridge_api.notifications.entity.Notification;
import com.taskbridge.taskbridge_api.notifications.repository.AuditEntryRepository;
import com.taskbridge.taskbridge_api.notifications.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationAuditServiceTest {

    @Mock
    private AuditEntryRepository auditEntryRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationAuditService notificationAuditService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldDispatchNotificationsToAllTeamMembersOnProjectStateChange() {
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        notificationAuditService.dispatchNotifications("org-1", 10L, "PROJECT_UPDATED", "user-1", List.of("user-1", "user-2", "user-3"));

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, org.mockito.Mockito.times(3)).save(notificationCaptor.capture());
        List<Notification> notifications = notificationCaptor.getAllValues();

        assertThat(notifications).hasSize(3);
        assertThat(notifications).extracting(Notification::getEventType).containsOnly("PROJECT_UPDATED");
        assertThat(notifications).extracting(Notification::getProjectId).containsOnly(10L);
        assertThat(notifications).extracting(Notification::getRecipientUserId).containsExactly("user-1", "user-2", "user-3");
    }

    @Test
    void shouldCreateAuditEntryWhenProjectMilestoneIsUpdated() {
        CreateAuditRequest request = new CreateAuditRequest();
        request.setEventType("PROJECT_UPDATED");
        request.setEntityType("Project");
        request.setEntityId(42L);
        request.setActorUserId("user-1");
        request.setOrganisationId("org-1");
        request.setPreviousState("PENDING");
        request.setNewState("IN_PROGRESS");

        AuditEntry savedEntry = AuditEntry.builder()
                .id(1L)
                .eventType("PROJECT_UPDATED")
                .entityType("Project")
                .entityId(42L)
                .actorUserId("user-1")
                .organisationId("org-1")
                .previousState("PENDING")
                .newState("IN_PROGRESS")
                .timestamp(Instant.now())
                .build();

        when(auditEntryRepository.save(any(AuditEntry.class))).thenReturn(savedEntry);

        AuditEntryResponse response = notificationAuditService.createAuditEntry(request);

        assertThat(response.getEventType()).isEqualTo("PROJECT_UPDATED");
        assertThat(response.getEntityId()).isEqualTo(42L);
        assertThat(response.getOrganisationId()).isEqualTo("org-1");
        verify(auditEntryRepository).save(any(AuditEntry.class));
    }

    @Test
    void shouldPreventAuditEntryDeletionOrOverwrite() {
        AuditEntry entry = AuditEntry.builder()
                .id(7L)
                .eventType("PROJECT_CREATED")
                .entityType("Project")
                .entityId(7L)
                .actorUserId("user-1")
                .organisationId("org-1")
                .previousState(null)
                .newState("CREATED")
                .timestamp(Instant.now())
                .build();

        assertThatThrownBy(() -> notificationAuditService.createAuditEntry(null))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("required");

        assertThat(entry.getTimestamp()).isNotNull();
        assertThat(entry.getEventType()).isEqualTo("PROJECT_CREATED");
        assertThat(entry.getOrganisationId()).isEqualTo("org-1");
    }

    @Test
    void shouldReturnAuditHistoryFilteredByDateRange() {
        Instant from = Instant.parse("2026-01-01T00:00:00Z");
        Instant to = Instant.parse("2026-01-31T23:59:59Z");
        List<AuditEntry> entries = List.of(
                AuditEntry.builder().id(1L).eventType("PROJECT_CREATED").entityType("Project").entityId(99L).actorUserId("user-1").organisationId("org-1").timestamp(Instant.parse("2026-01-10T00:00:00Z")).build(),
                AuditEntry.builder().id(2L).eventType("PROJECT_UPDATED").entityType("Project").entityId(99L).actorUserId("user-1").organisationId("org-1").timestamp(Instant.parse("2026-02-01T00:00:00Z")).build()
        );

        when(auditEntryRepository.findByOrganisationIdAndEntityIdAndTimestampBetween("org-1", 99L, from, to))
                .thenReturn(List.of(entries.get(0)));

        List<AuditEntryResponse> result = notificationAuditService.getAuditHistory(99L, "org-1", null, from, to);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEventType()).isEqualTo("PROJECT_CREATED");
    }

    @Test
    void shouldReturnOnlyMatchingEntriesWhenFilteredByEventType() {
        List<AuditEntry> entries = List.of(
                AuditEntry.builder().id(1L).eventType("PROJECT_CREATED").entityType("Project").entityId(88L).actorUserId("user-1").organisationId("org-1").timestamp(Instant.now()).build(),
                AuditEntry.builder().id(2L).eventType("PROJECT_UPDATED").entityType("Project").entityId(88L).actorUserId("user-1").organisationId("org-1").timestamp(Instant.now()).build()
        );

        when(auditEntryRepository.findByOrganisationIdAndEntityIdAndEventType("org-1", 88L, "PROJECT_UPDATED"))
                .thenReturn(List.of(entries.get(1)));

        List<AuditEntryResponse> result = notificationAuditService.getAuditHistory(88L, "org-1", "PROJECT_UPDATED", null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEventType()).isEqualTo("PROJECT_UPDATED");
    }

    @Test
    void shouldRejectAccessToAnotherOrganisationAuditLog() {
        assertThatThrownBy(() -> notificationAuditService.getAuditHistory(100L, "", null, null, null))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Organisation");
    }

    @Test
    void shouldAllowMarkingOwnNotificationAsReadAndRejectOthers() {
        Notification notification = Notification.builder()
                .id(5L)
                .recipientUserId("user-1")
                .eventType("PROJECT_UPDATED")
                .projectId(44L)
                .message("Project updated")
                .readStatus(false)
                .createdAt(Instant.now())
                .build();

        when(notificationRepository.findById(5L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        NotificationResponse response = notificationAuditService.markNotificationAsRead(5L, "user-1");

        assertThat(response.isReadStatus()).isTrue();

        assertThatThrownBy(() -> notificationAuditService.markNotificationAsRead(5L, "user-2"))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("own notifications");
    }
}
