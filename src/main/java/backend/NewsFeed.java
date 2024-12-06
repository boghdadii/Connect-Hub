package backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import java.util.stream.Collectors;

public class NewsFeed {

    private static final String POSTS_JSON_FILE = "Posts.json";
    private static final String STORIES_JSON_FILE = "Stories.json";
    private final ObjectMapper mapper = new ObjectMapper();
    private List<Post>postList;
    private List<Story>StoryList;

    public NewsFeed() {
        this.mapper.registerModule(new JavaTimeModule());
    }


    public void saveStories(List<Story> stories) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File("stories"), stories);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Post> fetchPosts(){
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.findAndRegisterModules();
            this.postList= mapper.readValue(new File("Posts.json"),mapper.getTypeFactory().constructCollectionType(List.class, Post.class));
        } catch (IOException e) {
            e.printStackTrace();
        }return postList;
    }

    public List<Story> fetchStories(){
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.findAndRegisterModules();
            this.StoryList= mapper.readValue(new File("Stories.json"),mapper.getTypeFactory().constructCollectionType(List.class, Story.class));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return StoryList;
    }

    public List<User>fetchFriendsList(){
//        JSONPObject
        return List.of(new User());
    }

    public List<User> fetchFriendSuggestions() {
        return List.of(new User());
    }

    public boolean savePost(String content, String author, boolean isStory) {
        return true;
    }

    public void removeExpiredStories() {
        // Load existing stories
        List<Story> stories = fetchStories();
        // Filter out expired stories
        List<Story> validStories = stories.stream()
                .filter(story -> {
                    LocalDateTime storyTime = story.getTimestamp();
                    // Keep stories within 24 hours
                    return storyTime.plusHours(24).isAfter(LocalDateTime.now());
                })
                .collect(Collectors.toList());

        // Save the filtered list back to the file
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(STORIES_JSON_FILE),validStories);
            System.out.println("Expired stories removed successfully!");
            StoryList=validStories;
        } catch (IOException e) {
            System.err.println("Error removing expired stories: " + e.getMessage());
        }

    }
//    public static void main(String args[]) throws IOException {
//        NewsFeed newsFeed=new NewsFeed();
//        newsFeed.fetchPosts();
//        newsFeed.removeExpiredStories();
//        newsFeed.fetchStories();
//        for(Post post: newsFeed.postList){
//            System.out.println(
//                    "postid:"+post.postID+
//                    "\nauthorid:"+post.AuthorID+
//                    "\ncontent:"+post.Content+
//                    "\ntime:"+post.Timestamp
//            );
//        }
//        for (Story story:newsFeed.StoryList){
//            System.out.println(
//                    "Storyid:"+story.getStoryID()+
//                            "\nauthorid:"+story.getAuthorID()+
//                            "\ncontent:"+story.getContent()+
//                            "\ntime:"+story.getTimestamp()
//            );
//        }
//
//    }
}
