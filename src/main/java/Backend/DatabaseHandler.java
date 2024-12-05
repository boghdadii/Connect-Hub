/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Backend;

/**
 *
 * @author melbo
 */
import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler {
    private static final String DATABASE_FILE = "contentDatabase.txt";

    public void saveContent(BaseContent content) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATABASE_FILE, true))) {
            writer.write(serializeContent(content));
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<BaseContent> loadAllContent() {
        List<BaseContent> contentList = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(DATABASE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                contentList.add(deserializeContent(line));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return contentList;
    }

    public void deleteContent(String contentId) {
        List<String> remainingContent = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(DATABASE_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.startsWith(contentId)) {
                    remainingContent.add(line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATABASE_FILE, false))) {
            for (String content : remainingContent) {
                writer.write(content);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String serializeContent(BaseContent content) {
        return content.getContentId() + "," +
                content.getAuthorId() + "," +
                content.getContent() + "," +
                content.getTimestamp() + "," +
                (content instanceof Story ? "Story" : "Post");
    }

    private BaseContent deserializeContent(String line) {
        String[] parts = line.split(",");
        String contentId = parts[0];
        String authorId = parts[1];
        String content = parts[2];
        LocalDateTime timestamp = LocalDateTime.parse(parts[3]);
        String type = parts[4];
        if (type.equals("Story")) {
            return new Story(contentId, authorId, content, timestamp);
        } else {
            return new Post(contentId, authorId, content, timestamp);
        }
    }
}

