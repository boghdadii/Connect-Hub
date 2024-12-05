/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Backend;

/**
 *
 * @author melbo
 */
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ContentManager {
    private List<BaseContent> contentList = new ArrayList<>();
    private DatabaseHandler databaseHandler;

    public ContentManager(DatabaseHandler databaseHandler) {
        this.databaseHandler = databaseHandler;
        loadContentFromDatabase();
    }

    public String createPost(String authorId, String content) {
        String contentId = UUID.randomUUID().toString();
        Post post = new Post(contentId, authorId, content, LocalDateTime.now());
        contentList.add(post);
        databaseHandler.saveContent(post);
        return contentId;
    }

    public String createStory(String authorId, String content) {
        String contentId = UUID.randomUUID().toString();
        Story story = new Story(contentId, authorId, content, LocalDateTime.now());
        contentList.add(story);
        databaseHandler.saveContent(story);
        return contentId;
    }

    public void removeExpiredStories() {
        List<BaseContent> toRemove = new ArrayList<>();
        for (BaseContent content : contentList) {
            if (content instanceof Story && content.isExpired()) {
                toRemove.add(content);
                databaseHandler.deleteContent(content.getContentId());
            }
        }
        contentList.removeAll(toRemove);
    }

    private void loadContentFromDatabase() {
        contentList.addAll(databaseHandler.loadAllContent());
    }
}

