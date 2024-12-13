package backend.notifications;

import backend.content.PostRepo;
import backend.groups.GroupRepo;
import backend.user.UserRepo;

import java.util.List;

public class NotificationService {
    private final NotificationRepo notificationRepo;
    private final UserRepo userRepo;
    private final GroupRepo groupRepo;
    private final PostRepo postRepo;

    public NotificationService(NotificationRepo notificationRepo, UserRepo userRepo, GroupRepo groupRepo, PostRepo postRepo) {
        this.notificationRepo = notificationRepo;
        this.userRepo = userRepo;
        this.groupRepo = groupRepo;
        this.postRepo = postRepo;
    }

    // Fetch all notifications for a specific user
    public List<Notification> fetchNotifications(String userId) {
        List<Notification> notifications = notificationRepo.getNotificationsByUser(userId);
        System.out.println("Fetched notifications for userId: " + userId + " -> " + notifications);
        return notifications;
    }

    // Notify user of a friend request
    public void notifyFriendRequest(String senderId, String receiverId) {
        System.out.println("Creating friend request notification from: " + senderId + " to: " + receiverId);

        String message = userRepo.findById(senderId)
                .map(user -> user.getUsername() + " sent you a friend request.")
                .orElse("You have a new friend request.");

        Notification notification = new Notification(
                java.util.UUID.randomUUID().toString(),
                receiverId,
                senderId,
                "FriendRequest",
                message,
                false
        );

        notificationRepo.addNotification(notification);
        System.out.println("Notification created: " + notification);
    }

    // Mark notifications as read
    public void markNotificationsAsRead(String userId) {
        notificationRepo.markNotificationsAsRead(userId);
        System.out.println("Marked notifications as read for userId: " + userId);
    }
}
