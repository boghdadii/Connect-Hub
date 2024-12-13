package backend.notifications;

import backend.groups.Group;
import backend.groups.GroupRepo;
import backend.content.Post;
import backend.user.User;
import backend.user.UserRepo;
import java.util.List;

import java.util.UUID;

public class NotificationService {
    private final NotificationRepo notificationRepo;
    private final UserRepo userRepo;
    private final GroupRepo groupRepo;

    public NotificationService(NotificationRepo notificationRepo, UserRepo userRepo, GroupRepo groupRepo) {
        this.notificationRepo = notificationRepo;
        this.userRepo = userRepo;
        this.groupRepo = groupRepo;
    }

    // Trigger a friend request notification
    public void notifyFriendRequest(String senderId, String receiverId) {
        User sender = userRepo.findById(senderId).orElse(null);
        User receiver = userRepo.findById(receiverId).orElse(null);

        if (sender != null && receiver != null) {
            String message = sender.getUsername() + " sent you a friend request.";
            Notification notification = new Notification(UUID.randomUUID().toString(), receiverId, "FriendRequest", message);
            notificationRepo.addNotification(notification);
        }
    }

    // Trigger a group activity notification
    public void notifyGroupActivity(String groupId, String userId, String activity) {
        Group group = groupRepo.findById(groupId).orElse(null);
        User user = userRepo.findById(userId).orElse(null);

        if (group != null && user != null) {
            String message = "Group " + group.getName() + ": " + activity;
            Notification notification = new Notification(UUID.randomUUID().toString(), userId, "GroupActivity", message);
            notificationRepo.addNotification(notification);
        }
    }

    // Notify about a new post in a group
    public void notifyNewPost(String groupId, Post post) {
        Group group = groupRepo.findById(groupId).orElse(null);

        if (group != null) {
            for (String memberId : group.getMemberIds()) {
                String message = "New post in group " + group.getName() + ".";
                Notification notification = new Notification(UUID.randomUUID().toString(), memberId, "NewPost", message);
                notificationRepo.addNotification(notification);
            }
        }
    }

    // Fetch notifications for a user
    public List<Notification> fetchNotifications(String userId) {
        return notificationRepo.getNotificationsByUser(userId);
    }

    // Mark all notifications as read for a user
    public void markNotificationsAsRead(String userId) {
        notificationRepo.markAllAsRead(userId);
    }
}
