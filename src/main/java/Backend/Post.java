/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Backend;
import java.time.LocalDateTime;

/**
 *
 * @author melbo
 */
public class Post extends BaseContent {
    public Post(String contentId, String authorId, String content, LocalDateTime timestamp) {
        super(contentId, authorId, content, timestamp);
    }

    @Override
    public boolean isExpired() {
        return false; // Posts are permanent and do not expire.
    }
}
