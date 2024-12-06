package backend;

import java.nio.file.Paths;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")


public abstract class Content {
    protected String ContentID;
    protected String AuthorID;
    protected String Content;
    protected LocalDateTime Timestamp;
    protected String Imagepath;

    public Content() {
    }

    public String getContentID() {
        return ContentID;
    }

    public void setContentID(String contentID) {
        ContentID = contentID;
    }

    public String getImagepath() {
        return Imagepath;
    }

    public void setImagepath(String imagepath) {
        Imagepath = imagepath;
    }

    public String getContent() {
        return Content;
    }
    public void setContent(String content) {
        this.Content = content;
    }
    public String getAuthorID() {
        return AuthorID;
    }
    public void setAuthorID(String AuthorID) {
        this.AuthorID = AuthorID;
    }
    public LocalDateTime getTimestamp() {
        return Timestamp;
    }
    public void setTimestamp(LocalDateTime Timestamp) {
        this.Timestamp = Timestamp;
    }
    public String getImagePath() {
        return Imagepath;
    }
    public void setImagePath(String imagePath) {
        this.Imagepath = imagePath;
    }
}
