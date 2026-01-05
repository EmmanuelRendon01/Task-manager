package com.taskmanager.infrastructure.adapter.out.notification;

import com.taskmanager.application.port.out.NotificationPort;
import com.taskmanager.domain.model.Notification;
import com.taskmanager.infrastructure.adapter.out.persistence.entity.NotificationEntity;
import com.taskmanager.infrastructure.adapter.out.persistence.repository.JpaNotificationRepository;
import com.taskmanager.infrastructure.mapper.NotificationMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class NotificationAdapter implements NotificationPort {

    private static final Logger logger = LoggerFactory.getLogger(NotificationAdapter.class);

    private final JpaNotificationRepository notificationRepository;
    private final NotificationMapper notificationMapper;

    public NotificationAdapter(JpaNotificationRepository notificationRepository, NotificationMapper notificationMapper) {
        this.notificationRepository = notificationRepository;
        this.notificationMapper = notificationMapper;
    }

    @Override
    public void send(UUID userId, String message) {
        Notification notification = Notification.create(userId, message);
        notificationRepository.save(notificationMapper.toEntity(notification));
        logger.info("[NOTIFICATION] User: {} - Message: {}", userId, message);
    }

    @Override
    public List<Notification> getNotificationsByUserId(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Notification> getUnreadNotificationsByUserId(UUID userId) {
        return notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(notificationMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public long countUnreadByUserId(UUID userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    public void markAsRead(UUID notificationId) {
        notificationRepository.findById(notificationId).ifPresent(entity -> {
            entity.setRead(true);
            notificationRepository.save(entity);
        });
    }

    @Override
    public void markAllAsRead(UUID userId) {
        List<NotificationEntity> unread = notificationRepository.findByUserIdAndReadFalseOrderByCreatedAtDesc(userId);
        unread.forEach(entity -> entity.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
