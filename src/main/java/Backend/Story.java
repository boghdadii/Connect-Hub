/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Backend;

/**
 *
 * @author melbo
 */
import java.time.Duration;
import java.time.LocalDateTime;

public class Story extends BaseContent {
    private static final Duration EXPIRATION_DURATION = Duration.ofHours(24);

    public Story(String contentId, String authorId, String content, LocalDateTime timestamp) {
        super(contentId, authorId, content, timestamp);
    }

    @Override
    public boolean isExpired() {
        LocalDateTime now = LocalDateTime.now();
        return Duration.between(timestamp, now).compareTo(EXPIRATION_DURATION) > 0;
    }
}

