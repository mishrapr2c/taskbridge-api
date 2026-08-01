package com.taskbridge.taskbridge_api.notifications.controller;

import com.taskbridge.taskbridge_api.notifications.dto.AuditEntryResponse;
import com.taskbridge.taskbridge_api.notifications.dto.CreateAuditRequest;
import com.taskbridge.taskbridge_api.notifications.dto.NotificationResponse;
import com.taskbridge.taskbridge_api.notifications.service.NotificationAuditService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

/**
 * REST controller for notifications and audit records.
 */
@RestController
@RequestMapping("/api")
public class NotificationAuditController {

    private static final Logger log = LoggerFactory.getLogger(NotificationAuditController.class);

    private final NotificationAuditService notificationAuditService;

    /**
     * Creates a notifications and audit controller.
     *
     * @param notificationAuditService notification and audit service
     */
    public NotificationAuditController(NotificationAuditService notificationAuditService) {
        this.notificationAuditService = notificationAuditService;
    }

    /**
     * Creates an audit entry.
     *
     * @param request validated audit request
     * @return created audit entry response
     */
    @PostMapping("/audit")
    public ResponseEntity<AuditEntryResponse> createAuditEntry(@Valid @RequestBody CreateAuditRequest request) {
        log.info("Creating audit entry for entity {}", request.getEntityId());
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationAuditService.createAuditEntry(request));
    }

    /**
     * Retrieves audit history for a project.
     *
     * @param projectId project identifier
     * @param organisationId tenant identifier from header
     * @param eventType optional event filter
     * @param from optional start timestamp
     * @param to optional end timestamp
     * @return matched audit entries
     */
    @GetMapping("/audit/{projectId}")
    public ResponseEntity<List<AuditEntryResponse>> getAuditHistory(
            @PathVariable Long projectId,
            @RequestHeader("X-Organisation-Id") String organisationId,
            @RequestParam(value = "eventType", required = false) String eventType,
            @RequestParam(value = "from", required = false) Instant from,
            @RequestParam(value = "to", required = false) Instant to) {
        log.info("Fetching audit history for project {} in organisation {}", projectId, organisationId);
        return ResponseEntity.ok(notificationAuditService.getAuditHistory(projectId, organisationId, eventType, from, to));
    }

    /**
     * Retrieves all notifications for a user.
     *
     * @param userId user identifier
     * @return notifications for the user
     */
    @GetMapping("/notifications/{userId}")
    public ResponseEntity<List<NotificationResponse>> getNotifications(@PathVariable String userId) {
        log.info("Fetching notifications for user {}", userId);
        return ResponseEntity.ok(notificationAuditService.getNotifications(userId));
    }

    /**
     * Marks a notification as read.
     *
     * @param id notification identifier
     * @param userId acting user identifier
     * @return updated notification response
     */
    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<NotificationResponse> markNotificationAsRead(
            @PathVariable("id") Long id,
            @RequestHeader("X-User-Id") String userId) {
        log.info("Marking notification {} as read for user {}", id, userId);
        return ResponseEntity.ok(notificationAuditService.markNotificationAsRead(id, userId));
    }
}
