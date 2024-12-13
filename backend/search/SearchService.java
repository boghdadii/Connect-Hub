package backend.search;

import backend.groups.Group;
import backend.groups.GroupRepo;
import backend.user.User;
import backend.user.UserRepo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SearchService {
    private final UserRepo userRepo;
    private final GroupRepo groupRepo;

    public SearchService(UserRepo userRepo, GroupRepo groupRepo) {
        this.userRepo = userRepo;
        this.groupRepo = groupRepo;
    }

    // Search for users by username
    public List<User> searchUsersByUsername(String username) {
        List<User> matchingUsers = new ArrayList<>();
        for (User user : userRepo.getAllUsers()) {
            if (user.getUsername().toLowerCase().contains(username.toLowerCase())) {
                matchingUsers.add(user);
            }
        }
        return matchingUsers;
    }

    // Add a friend
    public boolean addFriend(String userId, String friendId) throws IOException {
        Optional<User> userOpt = userRepo.findById(userId);
        Optional<User> friendOpt = userRepo.findById(friendId);

        if (userOpt.isPresent() && friendOpt.isPresent()) {
            User user = userOpt.get();
            user.addFriend(friendId);
            userRepo.saveUsers();
            return true;
        }
        return false;
    }

    // Remove a friend
    public boolean removeFriend(String userId, String friendId) throws IOException {
        Optional<User> userOpt = userRepo.findById(userId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.removeFriend(friendId);
            userRepo.saveUsers();
            return true;
        }
        return false;
    }

    // Block a user
    public boolean blockUser(String userId, String blockId) throws IOException {
        Optional<User> userOpt = userRepo.findById(userId);

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.blockUser(blockId);
            userRepo.saveUsers();
            return true;
        }
        return false;
    }

    // View a user's profile
    public User viewUserProfile(String userId) {
        Optional<User> userOpt = userRepo.findById(userId);
        return userOpt.orElse(null);
    }

    // Search for groups by name
    public List<Group> searchGroupsByName(String groupName) {
        List<Group> matchingGroups = new ArrayList<>();
        for (Group group : groupRepo.getAllGroups()) {
            if (group.getName().toLowerCase().contains(groupName.toLowerCase())) {
                matchingGroups.add(group);
            }
        }
        return matchingGroups;
    }

    // Join a group
    public boolean joinGroup(String groupId, String userId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (!group.getMemberIds().contains(userId)) {
                group.addJoinRequest(userId);
                groupRepo.saveGroups(); // Log the error
                return true;
            }
        }
        return false;
    }

    // Leave a group
    public boolean leaveGroup(String groupId, String userId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (group.getMemberIds().contains(userId)) {
                group.removeMember(userId);
                groupRepo.saveGroups(); // Log the error
                return true;
            }
        }
        return false;
    }

    // View a group's details (only if the user is a member)
    public Group viewGroup(String groupId, String userId) {
        Optional<Group> groupOpt = groupRepo.findById(groupId);
        if (groupOpt.isPresent()) {
            Group group = groupOpt.get();
            if (group.getMemberIds().contains(userId)) {
                return group; // Return the group if the user is a member
            }
        }
        return null; // Return null if the user is not a member
    }
}
