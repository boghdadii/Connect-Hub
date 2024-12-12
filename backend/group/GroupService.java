package backend.group;
import backend.content.Post;
import backend.user.User;

import java.util.List;

public class GroupService {
    private List<Group> groups;

    public GroupService(List<Group> groups) {
        this.groups = groups;
    }

    public void createGroup(String name, String description, User primaryAdmin) {
        Group group = new Group(name, description, primaryAdmin);
        groups.add(group);
    }

    public void joinGroup(User user, Group group) {
        group.addMember(user);
    }

    public void leaveGroup(User user, Group group) {
        group.removeMember(user);
    }

    public void promoteToAdmin(User primaryAdmin, User member, Group group) {
        if (group.getPrimaryAdmin().equals(primaryAdmin)) {
            group.promoteToAdmin(member);
        }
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

    public List<Group> getGroups() {
        return groups;
    }

}
