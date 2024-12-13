package backend.group;


import backend.content.Post;
import backend.user.User;

import java.util.ArrayList;
import java.util.List;

public class Group {
    
    private String ID;
    private String name;
    private String description;
    private String photoUrl;
    private User primaryAdmin;
    private List<User> members;
    private List<User> admins;
    private List<Post> posts;
//    private ContentService contentService; // Content service for managing posts
    public Group(String ID,String name, String description,String photoUrl ,User primaryAdmin) {
        this.ID=ID;
        this.name = name;
        this.description = description;
        this.photoUrl=photoUrl;
        this.primaryAdmin = primaryAdmin;
        this.members = new ArrayList<>();
        this.admins = new ArrayList<>();
        this.posts = new ArrayList<>();
        this.admins.add(primaryAdmin);
    }

    // Getters and Setters
    public String getID() {
        return ID;
    }

    public void setID(String ID) {
        this.ID = ID;
    }
    
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getPrimaryAdmin() {
        return primaryAdmin;
    }

    public void setPrimaryAdmin(User primaryAdmin) {
        this.primaryAdmin = primaryAdmin;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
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
    
    public void addAdmin(User admin) {
        if (!admins.contains(admin)) {
            admins.add(admin);
        }
    }

    public void removeAdmin(User admin) {
        admins.remove(admin);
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
