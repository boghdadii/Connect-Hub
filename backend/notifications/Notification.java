package backend.notifications;

import java.time.LocalDateTime;

public class Notification {
    private String id;
    private String userId; // The user the notification is for
    private String type; // Type of notification: "FriendRequest", "GroupActivity", "NewPost"
    private String message;
    private boolean isRead; // True if the notification has been read
    private LocalDateTime timestamp;

    public Notification(String id, String userId, String type, String message) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.message = message;
        this.isRead = false;
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return isRead;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void markAsRead() {
        this.isRead = true;
    }
}
