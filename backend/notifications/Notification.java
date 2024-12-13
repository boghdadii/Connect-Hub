package backend.notifications;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Notification {
    private String id;
    private String userId; // The recipient of the notification
    private String senderId; // The sender (e.g., the one who sent the friend request)
    private String type; // Type of notification (e.g., FriendRequest, GroupActivity, NewPost)
    private String message;
    private boolean isRead;

    // No-argument constructor for Jackson
    public Notification() {}

    @JsonCreator
    public Notification(
            @JsonProperty("id") String id,
            @JsonProperty("userId") String userId,
            @JsonProperty("senderId") String senderId,
            @JsonProperty("type") String type,
            @JsonProperty("message") String message,
            @JsonProperty("isRead") boolean isRead) {
        this.id = id;
        this.userId = userId;
        this.senderId = senderId;
        this.type = type;
        this.message = message;
        this.isRead = isRead;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
