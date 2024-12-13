package backend.search;


import backend.group.Group;
import backend.group.GroupService;
import backend.user.ControlUser;
import backend.user.User;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;


public class SearchService {

    private final ControlUser ControlUser;
    private GroupService groupService;

    public SearchService(ControlUser ControlUser, GroupService groupService) {
        this.ControlUser = ControlUser;
        this.groupService = groupService;
    }


    public List<Object> searchUsersAndGroupsByName(String query) {
        List<Object> results = new ArrayList<>();

        // Search for users
        for (User user : ControlUser.getUsers()) {
            if (user.getUsername().contains(query)&& !Objects.equals(user.getUserId(), ControlUser.getLoggedInUserId())&&!ControlUser.getUserByID(ControlUser.getLoggedInUserId()).getBlockedUsers().contains(user.getUserId())) {
                results.add(user);
            }
        }

        // Search for groups
        for (Group group : groupService.getGroups()) {
            if (group.getName().contains(query)){
                results.add(group);
            }
        }

        return results;
    }
}


