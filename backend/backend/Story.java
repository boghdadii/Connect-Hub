package backend;

import java.time.LocalDateTime;

public class Story extends Content{
    private String StoryID;

    public Story() {
    }

    public Story(String StoryID, String contentID, String authorID, String content, LocalDateTime timestamp, String Imagepath){
        this.StoryID=StoryID;// Unique ID for the Story
        this.AuthorID=authorID;
        this.Content=content;
        this.Timestamp=timestamp;
        this.Imagepath=Imagepath;
    }

    public String getStoryID() {
        return StoryID;
    }

    public void setStoryID(String storyID) {
        StoryID = storyID;
    }

}
