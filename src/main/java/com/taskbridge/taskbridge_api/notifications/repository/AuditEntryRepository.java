package com.taskbridge.taskbridge_api.notifications.repository;

import com.taskbridge.taskbridge_api.notifications.entity.AuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

/**
 * Persistence repository for audit entries.
 */
@Repository
public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    List<AuditEntry> findByOrganisationIdAndEntityId(String organisationId, Long entityId);

    List<AuditEntry> findByOrganisationIdAndEntityIdAndEventType(String organisationId, Long entityId, String eventType);

    List<AuditEntry> findByOrganisationIdAndEntityIdAndTimestampBetween(String organisationId, Long entityId, Instant from, Instant to);

    List<AuditEntry> findByOrganisationIdAndEntityIdAndEventTypeAndTimestampBetween(String organisationId, Long entityId, String eventType, Instant from, Instant to);
}
