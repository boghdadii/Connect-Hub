package backend.content;/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import backend.objectMapper.ObjectMapperConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PostRepo {
    private static final String POSTS_FILE = "posts.json";
    private final ObjectMapper objectMapper;
    private List<Post> posts;

    public PostRepo() throws IOException {
        this.objectMapper = ObjectMapperConfig.getConfiguredObjectMapper(); // Use the configured ObjectMapper
        loadPosts();
    }

    private void loadPosts() throws IOException {
        File file = new File(POSTS_FILE);
        if (file.exists()) {
            posts = objectMapper.readValue(file, new TypeReference<List<Post>>() {});
        } else {
            posts = new ArrayList<>();
        }
    }

    public List<Post> findPostsByUserId(String userId) {
        return posts.stream()
                    .filter(post -> post.getAuthorID().equals(userId))
                    .collect(Collectors.toList());
    }

    public void savePost(Post post) throws IOException {
        posts.add(post);
        savePostsToFile();
    }

    private void savePostsToFile() throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(POSTS_FILE), posts);
    }
}
