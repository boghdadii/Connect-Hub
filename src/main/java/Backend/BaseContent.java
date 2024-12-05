/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package Backend;

/**
 *
 * @author melbo
 */
import java.time.LocalDateTime;

public abstract class BaseContent {
    protected String contentId;
    protected String authorId;
    protected String content;
    protected LocalDateTime timestamp;

    public BaseContent(String contentId, String authorId, String content, LocalDateTime timestamp) {
        this.contentId = contentId;
        this.authorId = authorId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getContentId() {
        return contentId;
    }

    public String getAuthorId() {
        return authorId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public abstract boolean isExpired();
}

