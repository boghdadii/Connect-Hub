package backend.notifications;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class NotificationRepo {
    private final List<Notification> notifications = new ArrayList<>();

    // Add a new notification
    public void addNotification(Notification notification) {
        notifications.add(notification);
    }

    // Get notifications for a specific user
    public List<Notification> getNotificationsByUser(String userId) {
        return notifications.stream()
                .filter(notification -> notification.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    // Mark all notifications for a user as read
    public void markAllAsRead(String userId) {
        notifications.stream()
                .filter(notification -> notification.getUserId().equals(userId))
                .forEach(Notification::markAsRead);
    }
}
