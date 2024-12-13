package backend.groups;

import backend.objectMapper.ObjectMapperConfig;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class GroupRepo {
    private final String FILE_PATH = "groups.json";
    private List<Group> groups;
    private final ObjectMapper objectMapper;

    public GroupRepo() {
        objectMapper = ObjectMapperConfig.getConfiguredObjectMapper();
        loadGroups();
    }

    private void loadGroups() {
        try {
            File file = new File(FILE_PATH);
            if (file.exists()) {
                groups = objectMapper.readValue(file, new TypeReference<>() {});
            } else {
                groups = new ArrayList<>();
            }
        } catch (Exception e) {
            groups = new ArrayList<>();
        }
    }

    public void saveGroups() {
        try {
            objectMapper.writeValue(new File(FILE_PATH), groups);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Group> getAllGroups() {
        return groups;
    }

    public Optional<Group> findById(String groupId) {
        return groups.stream().filter(group -> group.getGroupId().equals(groupId)).findFirst();
    }

    public void addGroup(Group group) {
        groups.add(group);
        saveGroups();
    }

    public void deleteGroup(String groupId) {
        groups.removeIf(group -> group.getGroupId().equals(groupId));
        saveGroups();
    }
}
