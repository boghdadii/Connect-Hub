/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 *
 * @author Hello
 */
public class UserFactory {

    // Factory method to create a new User instance
    public static User createUser(String email, String username, String password, String dateOfBirth, String gender) {
        return new User(
            UUID.randomUUID().toString(), // Generate unique user ID
            email,
            username,
            password,
            dateOfBirth,
            gender,
            "offline", // Default status
            "", // Default profile photo path
            "", // Default cover photo path
            "", // Default bio
            new ArrayList<>(), // Default empty friends list
            new ArrayList<>(), // Default empty pending friend requests
            new ArrayList<>()  // Default empty blocked users
        );
    }
}
