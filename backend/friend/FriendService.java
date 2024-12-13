/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend.friend;

import backend.content.PostRepo;
import backend.groups.GroupRepo;
import backend.notifications.NotificationRepo;
import backend.notifications.NotificationService;
import backend.user.User;
import backend.user.UserRepo;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

public class FriendService {

    private final UserRepo userRepo;
    private final NotificationService notificationService;

    public FriendService(UserRepo userRepo, NotificationService notificationService) {
        this.userRepo = userRepo;
        this.notificationService = notificationService;
    }

    public void sendFriendRequest(String senderId, String receiverId) throws IOException {
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        sender.addSentFriendRequest(receiverId);
        receiver.addPendingRequest(senderId);

        userRepo.saveUser(sender);
        userRepo.saveUser(receiver);

        // Create a friend request notification
        notificationService.notifyFriendRequest(senderId, receiverId);

        System.out.println("Friend request sent from: " + senderId + " to: " + receiverId);
    }

    public void acceptFriendRequest(String receiverId, String senderId) throws IOException {
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        // Add each other as friends
        userRepo.addFriend(receiverId, senderId);
        userRepo.addFriend(senderId, receiverId);

        // Remove the friend request
        userRepo.removePendingFriendRequest(receiverId, senderId);
        userRepo.removeSentFriendRequest(senderId, receiverId);

        // Save changes
        userRepo.saveUser(receiver);
        userRepo.saveUser(sender);

        System.out.println("Friend request accepted between: " + receiverId + " and " + senderId);
    }

    public void declineFriendRequest(String receiverId, String senderId) throws IOException {
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        // Remove the friend request
        userRepo.removePendingFriendRequest(receiverId, senderId);
        userRepo.removeSentFriendRequest(senderId, receiverId);

        // Save changes
        userRepo.saveUser(receiver);
        userRepo.saveUser(sender);

        System.out.println("Friend request declined between: " + receiverId + " and " + senderId);
}


    public List<User> suggestFriends(String userId) {
       User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
       List<String> blockedUsers = user.getBlockedUsers(); // Fetch the user's blocked users
       List<User> allUsers = userRepo.getAllUsers();

       // Exclude blocked users and already friends
       return allUsers.stream()
               .filter(u -> !blockedUsers.contains(u.getUserId())) // Exclude blocked users
               .filter(u -> !user.getFriends().contains(u.getUserId())) // Exclude friends
               .filter(u -> !u.getUserId().equals(userId)) // Exclude the user themselves
               .collect(Collectors.toList());
   }
    public void blockUser(String userId, String friendId) throws IOException {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));

        user.getBlockedUsers().add(friendId); // Add to blocked list
        user.getFriends().remove(friendId); // Remove from friends list
        friend.getFriends().remove(userId); // Remove from the friend's list

        userRepo.saveUser(user);
        userRepo.saveUser(friend);
    }

    public void removeFriend(String userId, String friendId) throws IOException {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));

        user.getFriends().remove(friendId); // Remove from user's friends list
        friend.getFriends().remove(userId); // Remove from friend's friends list

        userRepo.saveUser(user);
        userRepo.saveUser(friend);
    }

    public List<User> getFriends(String userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));

        return user.getFriends().stream()
                .map(friendId -> userRepo.findById(friendId).orElse(null))
                .filter(friend -> friend != null)
                .collect(Collectors.toList());
    }
    
    public boolean isFriend(String userId, String friendId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return user.getFriends().contains(friendId); // Check if friendId exists in user's friend list
    }
    
    public void removeFromSuggestions(String userId, String friendId) {
        try {
            User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
            User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));
            List<String> exclusions = user.getBlockedUsers(); // Get the list of blocked users
            exclusions.addAll(user.getFriends()); // Add existing friends to exclusions
            exclusions.add(friendId); // Add the specific blocked user

            userRepo.saveUser(user); // Save updated user data
        } catch (IOException ex) {
            // Log or handle the exception as needed
            System.err.println("Error updating user suggestions: " + ex.getMessage());
        }
    }


    public String getFriendStatus(String friendId) {
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));
        return friend.getStatus();
    }
}

