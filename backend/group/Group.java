package backend.group;


import backend.content.Post;
import backend.user.User;

import java.util.ArrayList;
import java.util.List;

public class Group {

    private String name;
    private String description;
    private User primaryAdmin;
    private List<User> members;
    private List<User> admins;
    private List<Post> posts;
//    private ContentService contentService; // Content service for managing posts
    public Group(String name, String description, User primaryAdmin) {
        this.name = name;
        this.description = description;
        this.primaryAdmin = primaryAdmin;
        this.members = new ArrayList<>();
        this.admins = new ArrayList<>();
        this.posts = new ArrayList<>();
        this.members.add(primaryAdmin);
        this.admins.add(primaryAdmin);
    }

    // Getters
    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public User getPrimaryAdmin() {
        return primaryAdmin;
    }

    public List<User> getMembers() {
        return members;
    }

    public List<User> getAdmins() {
        return admins;
    }

    public List<Post> getPosts() {
        return posts;
    }

    // Add member
    public void addMember(User user) {
        if (!members.contains(user)) {
            members.add(user);
        }
    }

    // Remove member
    public void removeMember(User user) {
        members.remove(user);
        admins.remove(user);
    }

    // Promote member to admin (only primary admin can do this)
    public void promoteToAdmin(User user) {
        if (members.contains(user) && !admins.contains(user)) {
            admins.add(user);
        }
    }

    // Add post
    public void addPost(Post post) {
        posts.add(post);
    }
// Edit post (delegating to ContentService)
    public boolean editPost(String postId, String newContent, User user) {
        for (Post post : posts) {
            if (post.getPostId().equals(postId)) {
                return contentService.editContent(post, newContent, user, admins.contains(user));
            }
        }
        return false;
    }

    // Delete post (delegating to ContentService)
    public boolean deletePost(String postId, User user) {
        for (Post post : posts) {
            if (post.getPostId().equals(postId)) {
                return contentService.deleteContent(post, user, admins.contains(user),this);
            }
        }
        return false;
    }
}
