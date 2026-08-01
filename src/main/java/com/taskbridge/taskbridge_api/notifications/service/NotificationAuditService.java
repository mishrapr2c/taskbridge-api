package com.taskbridge.taskbridge_api.notifications.service;

import com.taskbridge.taskbridge_api.common.exception.ForbiddenException;
import com.taskbridge.taskbridge_api.common.exception.ResourceNotFoundException;
import com.taskbridge.taskbridge_api.common.exception.ValidationException;
import com.taskbridge.taskbridge_api.notifications.dto.AuditEntryResponse;
import com.taskbridge.taskbridge_api.notifications.dto.CreateAuditRequest;
import com.taskbridge.taskbridge_api.notifications.dto.NotificationResponse;
import com.taskbridge.taskbridge_api.notifications.entity.AuditEntry;
import com.taskbridge.taskbridge_api.notifications.entity.Notification;
import com.taskbridge.taskbridge_api.notifications.repository.AuditEntryRepository;
import com.taskbridge.taskbridge_api.notifications.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for audit records and notifications.
 */
@Service
public class NotificationAuditService {

    private static final Logger log = LoggerFactory.getLogger(NotificationAuditService.class);

    private final AuditEntryRepository auditEntryRepository;
    private final NotificationRepository notificationRepository;

    /**
     * Creates a notification and audit service.
     *
     * @param auditEntryRepository audit persistence repository
     * @param notificationRepository notification persistence repository
     */
    public NotificationAuditService(AuditEntryRepository auditEntryRepository, NotificationRepository notificationRepository) {
        this.auditEntryRepository = auditEntryRepository;
        this.notificationRepository = notificationRepository;
    }

    /**
     * Creates an immutable audit entry.
     *
     * @param request audit creation request
     * @return persisted audit response
     */
    @Transactional
    public AuditEntryResponse createAuditEntry(CreateAuditRequest request) {
        validate(request);
        AuditEntry entry = AuditEntry.builder()
                .eventType(request.getEventType())
                .entityType(request.getEntityType())
                .entityId(request.getEntityId())
                .actorUserId(request.getActorUserId())
                .organisationId(request.getOrganisationId())
                .previousState(request.getPreviousState())
                .newState(request.getNewState())
                .timestamp(Instant.now())
                .build();
        AuditEntry saved = auditEntryRepository.save(entry);
        log.info("Created audit entry {} for entity {} in organisation {}", saved.getId(), saved.getEntityId(), saved.getOrganisationId());
        return AuditEntryResponse.from(saved);
    }

    /**
     * Retrieves audit history for a project within a tenant.
     *
     * @param projectId project identifier
     * @param organisationId tenant identifier
     * @param eventType optional event filter
     * @param from optional range start
     * @param to optional range end
     * @return matching audit entries
     */
    @Transactional(readOnly = true)
    public List<AuditEntryResponse> getAuditHistory(Long projectId, String organisationId, String eventType, Instant from, Instant to) {
        validateTenantContext(organisationId);
        if (projectId == null) {
            throw new ValidationException("Project id is required");
        }
        List<AuditEntry> entries;
        if (eventType == null || eventType.isBlank()) {
            if (from != null && to != null) {
                entries = auditEntryRepository.findByOrganisationIdAndEntityIdAndTimestampBetween(organisationId, projectId, from, to);
            } else {
                entries = auditEntryRepository.findByOrganisationIdAndEntityId(organisationId, projectId);
            }
        } else if (from != null && to != null) {
            entries = auditEntryRepository.findByOrganisationIdAndEntityIdAndEventTypeAndTimestampBetween(organisationId, projectId, eventType, from, to);
        } else {
            entries = auditEntryRepository.findByOrganisationIdAndEntityIdAndEventType(organisationId, projectId, eventType);
        }
        return entries.stream().map(AuditEntryResponse::from).collect(Collectors.toList());
    }

    /**
     * Retrieves notifications for a user.
     *
     * @param userId target user id
     * @return notification responses
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new ValidationException("User id is required");
        }
        return notificationRepository.findByRecipientUserId(userId).stream()
                .map(NotificationResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Marks a notification as read.
     *
     * @param notificationId notification id
     * @param userId acting user id
     * @return updated notification response
     */
    @Transactional
    public NotificationResponse markNotificationAsRead(Long notificationId, String userId) {
        if (notificationId == null) {
            throw new ValidationException("Notification id is required");
        }
        if (userId == null || userId.isBlank()) {
            throw new ValidationException("User id is required");
        }
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getRecipientUserId().equals(userId)) {
            throw new ForbiddenException("Users can only access their own notifications");
        }
        notification.setReadStatus(true);
        Notification saved = notificationRepository.save(notification);
        log.info("Marked notification {} as read for user {}", notificationId, userId);
        return NotificationResponse.from(saved);
    }

    /**
     * Dispatches notifications to project team members.
     *
     * @param organisationId tenant identifier
     * @param projectId project identifier
     * @param eventType event type
     * @param actorUserId acting user id
     * @param teamMembers team member ids
     */
    @Transactional
    public void dispatchNotifications(String organisationId, Long projectId, String eventType, String actorUserId, List<String> teamMembers) {
        validateTenantContext(organisationId);
        if (projectId == null) {
            throw new ValidationException("Project id is required");
        }
        if (teamMembers == null || teamMembers.isEmpty()) {
            return;
        }
        for (String recipientUserId : teamMembers) {
            Notification notification = Notification.builder()
                    .recipientUserId(recipientUserId)
                    .eventType(eventType)
                    .projectId(projectId)
                    .message("Project " + eventType + " was triggered by " + actorUserId)
                    .readStatus(false)
                    .createdAt(Instant.now())
                    .build();
            notificationRepository.save(notification);
        }
        log.info("Dispatched {} notifications for project {} in organisation {}", teamMembers.size(), projectId, organisationId);
    }

    private void validate(CreateAuditRequest request) {
        if (request == null) {
            throw new ValidationException("Audit request is required");
        }
        validateTenantContext(request.getOrganisationId());
    }

    private void validateTenantContext(String organisationId) {
        if (organisationId == null || organisationId.isBlank()) {
            throw new ValidationException("Organisation id is required");
        }
    }
}
