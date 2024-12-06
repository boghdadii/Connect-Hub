package backend;

import java.time.LocalDateTime;

public class Post extends Content{
    private String postId;// Unique ID for the post
    private String authorId;
    private String content;
    private String timestamp;
    private String imagePath;

    //default constructor
    public Post() {
    }

    //Constructor
    public Post(String postId, String authorId, String content, String timestamp, String imagePath) {
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
        this.timestamp = timestamp;
        this.imagePath = imagePath;
    }
    
    // Factory method for creating a post with a generated timestamp
    public static Post create(String postId, String authorId, String content, String imagePath) {
        String timestamp = LocalDateTime.now().toString(); // Generate current timestamp
        return new Post(postId, authorId, content, timestamp, imagePath);
    }
    
    //Setters and Getters

    public String getPostId() {
        return postId;
    }

    public void setPostId(String postId) {
        this.postId = postId;
    }

    
    @Override
    public String toString() {
        return "Post{" +
                "postId='" + postId + '\'' +
                ", authorId='" + authorId + '\'' +
                ", content='" + content + '\'' +
                ", timestamp='" + timestamp + '\'' +
                ", imagePath='" + imagePath + '\'' +
                '}';
    }
}
