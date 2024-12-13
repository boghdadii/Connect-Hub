package backend.group;
import backend.content.Post;
import backend.user.User;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GroupService {
    private Map<String,Group> groupRepo;

    public GroupService() {
        this.groupRepo = groupRepo;
    }

    public Group createGroup(String name, String description, String photoUrl, User primaryAdmin) {
        String id = UUID.randomUUID().toString();
        Group newGroup = new Group(id, name, description, photoUrl, primaryAdmin);
        groupRepo.put(id, newGroup);
        return newGroup;
    }
    
    // Delete a group
    public boolean deleteGroup(String groupId, User requester) {
        Group group = groupRepo.get(groupId);
        if (group != null && group.getPrimaryAdmin().equals(requester)) {
            groupRepo.remove(groupId);
            return true;
        }
        return false;
    }
    
    public boolean addMember(String groupId, User member) {
        Group group = groupRepo.get(groupId);
        if (group != null) {
            group.addMember(member);
            return true;
        }
        return false;
    }

    // Remove a member from a group
    public boolean removeMember(String groupId, User member, User requester) {
        Group group = groupRepo.get(groupId);
        if (group != null && (group.getAdmins().contains(requester) || group.getPrimaryAdmin().equals(requester))) {
            group.removeMember(member);
            return true;
        }
        return false;
    }

    // Promote a member to admin
    public boolean promoteToAdmin(String groupId, User member, User requester) {
        Group group = groupRepo.get(groupId);
        if (group != null && group.getPrimaryAdmin().equals(requester)) {
            group.addAdmin(member);
            return true;
        }
        return false;
    }

    // Demote an admin
    public boolean demoteAdmin(String groupId, User admin, User requester) {
        Group group = groupRepo.get(groupId);
        if (group != null && group.getPrimaryAdmin().equals(requester)) {
            group.removeAdmin(admin);
            return true;
        }
        return false;
    }

    public void joinGroup(User user, Group group) {
        group.addMember(user);
    }

    public void leaveGroup(User user, Group group) {
        group.removeMember(user);
    }

    public void addPost(Group group, Post post) {
        group.addPost(post);
    }

    public void editPost(Group group, String postId, String newContent, User editor) {
        group.editPost(postId, newContent, editor);
    }

    public void deletePost(Group group, String postId, User deleter) {
        group.deletePost(postId, deleter);
    }
}
