package com.taskbridge.taskbridge_api.notifications.repository;

import com.taskbridge.taskbridge_api.notifications.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Persistence repository for notifications.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientUserId(String recipientUserId);
}
