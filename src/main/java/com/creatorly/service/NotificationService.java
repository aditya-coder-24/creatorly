package com.creatorly.service;

import com.creatorly.dto.NotificationResponseDto;
import com.creatorly.entity.Notification;
import com.creatorly.entity.User;
import com.creatorly.exception.ResourceNotFoundException;
import com.creatorly.exception.UnauthorizedActionException;
import com.creatorly.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void createNotification(User user, String type, String message, Long relatedEntityId) {
        Notification n = new Notification();
        n.setUser(user);
        n.setNotificationType(type);
        n.setNotificationMessage(message);
        n.setRelatedEntityId(relatedEntityId);
        n.setIsRead(false);
        notificationRepository.save(n);
    }

    public List<NotificationResponseDto> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public NotificationResponseDto markAsRead(Long notificationId, Long userId) {
        Notification n = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found."));
        if (!n.getUser().getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to modify this notification.");
        }
        n.setIsRead(true);
        return toDto(notificationRepository.save(n));
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        for (Notification n : list) {
            if (!Boolean.TRUE.equals(n.getIsRead())) {
                n.setIsRead(true);
            }
        }
        notificationRepository.saveAll(list);
    }

    public NotificationResponseDto toDto(Notification n) {
        NotificationResponseDto dto = new NotificationResponseDto();
        dto.setId(n.getId());
        dto.setNotificationType(n.getNotificationType());
        dto.setNotificationMessage(n.getNotificationMessage());
        dto.setRelatedEntityId(n.getRelatedEntityId());
        dto.setIsRead(n.getIsRead());
        dto.setCreatedAt(n.getCreatedAt());
        return dto;
    }
}
