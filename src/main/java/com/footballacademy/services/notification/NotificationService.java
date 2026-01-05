package com.footballacademy.services.notification;

import com.footballacademy.model.Notification;
import com.footballacademy.repository.NotificationRepository;
import com.footballacademy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SimpMessageSendingOperations messagingTemplate;

    public List<Notification> getNotificationsForUser(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserId(userId);
        return notifications != null ? notifications : Collections.emptyList();
    }

    public Notification addNotification(String title, String content, Long userId) {
        Notification notification = new Notification(title, content, userId);
        notificationRepository.save(notification);
        sendNotificationNumberUpdateSignal(userId);
        return notification;
    }

    public long countUnreadNotifications(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public Notification markAsRead(Long notificationId) {
        Optional<Notification> optionalNotification = notificationRepository.findById(notificationId);
        if (optionalNotification.isEmpty()) {
            return null;
        }
        Notification notification = optionalNotification.get();
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    public void sendNotificationNumberUpdateSignal(Long userId) {
        messagingTemplate.convertAndSend(
                "/topic/notifications/" + userId,
                new NotificationUpdateSignal(true)
        );
    }

    public static class NotificationUpdateSignal {
        private boolean NotificationsAreUpdated;

        public NotificationUpdateSignal(boolean notificationsAreUpdated) {
            this.NotificationsAreUpdated = notificationsAreUpdated;
        }

        public boolean isNotificationsAreUpdated() {
            return NotificationsAreUpdated;
        }

        public void setNotificationsAreUpdated(boolean notificationsAreUpdated) {
            this.NotificationsAreUpdated = notificationsAreUpdated;
        }
    }
}






