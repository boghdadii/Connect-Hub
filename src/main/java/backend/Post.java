package backend;

import java.time.LocalDateTime;


public class Post extends Content{

    public String postID;

    public Post() {
    }


    public Post(String postID, String content, String authorID , String contentID, LocalDateTime timestamp, String Imagepath){
        super();
        this.postID=postID;
        this.AuthorID=authorID;
        this.ContentID=contentID;
        this.Content=content;
        this.Timestamp=timestamp;
        this.Imagepath=Imagepath;
    }

    // Getters and Setters
    public String getPostID() {
        return postID;
    }
    public void setPostID(String postID) {
        this.postID = postID;
    }

}

