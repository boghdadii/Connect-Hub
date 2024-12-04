/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author Hello
 */
public class UserRepo {

    private static final String USERS_FILE = "users.json";
    private ObjectMapper mapper;

    public UserRepo(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public Map<String, User> loadUsers() {
        try {
            File file = new File(USERS_FILE);
            if (file.exists()) {
                return mapper.readValue(file, mapper.getTypeFactory().constructMapType(HashMap.class, String.class, User.class));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return new HashMap<>();
    }

    public void saveUsers(Map<String, User> users) {
        try {
            mapper.writeValue(new File(USERS_FILE), users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
