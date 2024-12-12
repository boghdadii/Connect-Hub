/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author Hello
 */
public class FriendService {

    private final UserRepo userRepo;

    public FriendService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    // Send friend request
    public void sendFriendRequest(String senderId, String receiverId) throws IOException {
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        // Check if already friends or a pending request exists
        if (sender.getFriends().contains(receiverId) || sender.getPendingFriendRequests().contains(receiverId)) {
            throw new IllegalArgumentException("Friend request already exists or user is already a friend.");
        }

        // Add the request
        receiver.getPendingFriendRequests().add(senderId);

        // Save changes
        userRepo.saveUser(sender);
        userRepo.saveUser(receiver);
    }


    // Accept friend request
    public void acceptFriendRequest(String receiverId, String senderId) throws IOException {
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));
        User sender = userRepo.findById(senderId).orElseThrow(() -> new IllegalArgumentException("Sender not found"));

        // Ensure the request exists
        if (!receiver.getPendingFriendRequests().remove(senderId)) {
            throw new IllegalArgumentException("No pending friend request from this user.");
        }

        // Add to friends list
        sender.getFriends().add(receiverId);
        receiver.getFriends().add(senderId);

        // Save updates
        userRepo.saveUser(receiver);
        userRepo.saveUser(sender);
    }

    // Decline friend request
    public void declineFriendRequest(String receiverId, String senderId) throws IOException {
        User receiver = userRepo.findById(receiverId).orElseThrow(() -> new IllegalArgumentException("Receiver not found"));

        // Ensure the request exists
        if (!receiver.getPendingFriendRequests().remove(senderId)) {
            throw new IllegalArgumentException("No pending friend request from this user.");
        }

        // Save the updated user
        userRepo.saveUser(receiver);
    }

    // Suggest friends (users not already friends or pending requests)
    public List<User> suggestFriends(String userId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<String> exclusions = new ArrayList<>(user.getFriends());
        exclusions.addAll(user.getPendingFriendRequests());

        // Exclude users who have sent requests to this user
        exclusions.addAll(userRepo.getAllUsers().stream()
                .filter(u -> u.getPendingFriendRequests().contains(userId))
                .map(User::getUserId)
                .collect(Collectors.toList()));

        exclusions.add(userId); // Exclude self

        return userRepo.getAllUsers().stream()
                .filter(u -> !exclusions.contains(u.getUserId()))
                .collect(Collectors.toList());
    }

    // Block user
    public void blockUser(String blockerId, String blockeeId) throws IOException {
        User blocker = userRepo.findById(blockerId).orElseThrow(() -> new IllegalArgumentException("Blocker not found"));

        if (blocker.getBlockedUsers().contains(blockeeId)) {
            throw new IllegalArgumentException("User already blocked.");
        }

        blocker.getBlockedUsers().add(blockeeId);
        blocker.getFriends().remove(blockeeId); // Remove from friends if present

        userRepo.saveUser(blocker);
    }

    // Remove friend
    public void removeFriend(String userId, String friendId) throws IOException {
        User user = userRepo.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));

        // Remove each other from friend lists
        if (!user.getFriends().remove(friendId)) {
            throw new IllegalArgumentException("Friend not found in user's friend list");
        }
        friend.getFriends().remove(userId);

        // Save changes
        userRepo.saveUser(user);
        userRepo.saveUser(friend);
    }


    // Get friend status (online/offline)
    public String getFriendStatus(String friendId) {
        User friend = userRepo.findById(friendId).orElseThrow(() -> new IllegalArgumentException("Friend not found"));
        return friend.getStatus();
    }
}

