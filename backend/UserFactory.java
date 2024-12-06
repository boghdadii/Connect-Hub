/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.util.List;
import java.util.UUID;

/**
 *
 * @author Hello
 */
public class UserFactory {
    // This method is responsible for creating a new User
    public static User createUser(String userId, String email, String username, String password, String dateOfBirth,String gender,String status ,String profilePhotoPath, String coverPhotoPath, String bio , List<String> friends) {
        return new User(UUID.randomUUID().toString(), email, username, password,dateOfBirth,gender,status ,profilePhotoPath, coverPhotoPath, bio, friends);
    }
}
