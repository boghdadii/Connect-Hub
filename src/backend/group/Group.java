package backend.group;

import java.util.ArrayList;
import java.util.List;

public class Group {
    private String groupId;
    private String name;
    private String description;
    private String groupPhotoPath; // Path to the group photo
    private String primaryAdminId;
    private List<String> adminIds = new ArrayList<>();
    private List<String> memberIds = new ArrayList<>();
    private List<String> postIds = new ArrayList<>();
    private List<String> joinRequests = new ArrayList<>(); // New list to track join requests

    public Group(String groupId, String name, String description, String groupPhotoPath, String primaryAdminId) {
        this.groupId = groupId;
        this.name = name;
        this.description = description;
        this.groupPhotoPath = groupPhotoPath;
        this.primaryAdminId = primaryAdminId;
        this.adminIds.add(primaryAdminId);
        this.memberIds.add(primaryAdminId); // Creator is the first member
    }

    public Group() {
        this.joinRequests = new ArrayList<>();
        this.postIds = new ArrayList<>();
        this.memberIds = new ArrayList<>();
        this.adminIds = new ArrayList<>();
    }

    public String getGroupId() { return groupId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getGroupPhotoPath() { return groupPhotoPath; }
    public String getPrimaryAdminId() { return primaryAdminId; }
    public List<String> getAdminIds() { return adminIds; }
    public List<String> getMemberIds() { return memberIds; }
    public List<String> getPostIds() { return postIds; }
    public List<String> getJoinRequests() { return joinRequests; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setGroupPhotoPath(String groupPhotoPath) { this.groupPhotoPath = groupPhotoPath; }

    public void addAdmin(String userId) {
        if (!adminIds.contains(userId)) adminIds.add(userId);
    }

    public void removeAdmin(String userId) {
        adminIds.remove(userId);
    }

    public void addMember(String userId) {
        if (!memberIds.contains(userId)) memberIds.add(userId);
    }

    public void removeMember(String userId) {
        memberIds.remove(userId);
    }

    public void addPost(String postId) {
        postIds.add(postId);
    }

    public void removePost(String postId) {
        postIds.remove(postId);
    }

    public void addJoinRequest(String userId) {
        if (!joinRequests.contains(userId)) joinRequests.add(userId);
    }

    public void removeJoinRequest(String userId) {
        joinRequests.remove(userId);
    }
}
