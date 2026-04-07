package com.citybus.service;

import com.citybus.dto.MessageDto;
import com.citybus.entity.Notification;
import com.citybus.entity.User;
import com.citybus.repository.NotificationRepository;
import com.citybus.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public List<MessageDto> getMessages(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(n -> new MessageDto(n.getId(), n.getCategory(),
                        n.getDesensitizedContent() != null ? n.getDesensitizedContent() : n.getContent(),
                        n.isReadFlag(), n.getCreatedAt()))
                .collect(Collectors.toList());
    }

    public void markRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId).orElseThrow();
        if (!notification.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Forbidden");
        }
        notification.setReadFlag(true);
        notificationRepository.save(notification);
    }

    public void createNotification(Long userId, String category, String content, String sensitivity) {
        User user = userRepository.findById(userId).orElseThrow();
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setCategory(category);
        notification.setContent(content);
        notification.setSensitivityLevel(sensitivity);
        notification.setDesensitizedContent(desensitize(content, sensitivity));
        notification.setReadFlag(false);
        notification.setCreatedAt(OffsetDateTime.now());
        notificationRepository.save(notification);
    }

    private String desensitize(String content, String sensitivity) {
        if ("HIGH".equalsIgnoreCase(sensitivity)) {
            return content.replaceAll("(\\d{3})\\d{3}(\\d{4})", "***");
        }
        return content;
    }
}
