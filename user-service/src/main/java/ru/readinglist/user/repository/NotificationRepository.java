package ru.readinglist.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.readinglist.user.entity.Notification;
import ru.readinglist.user.entity.NotificationType;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    List<Notification> findByUserId(UUID userId);

    List<Notification> findByUserIdAndIsRead(UUID userId, boolean isRead);

    List<Notification> findByUserIdAndType(UUID userId, NotificationType type);
}
