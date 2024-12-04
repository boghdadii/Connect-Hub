/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.util.UUID;

/**
 *
 * @author Hello
 */
public class UserFactory {
    // This method is responsible for creating a new User
    public static User createUser(String email, String username, String password, String dateOfBirth, String gender) {
        return new User(UUID.randomUUID().toString(), email, username, password, dateOfBirth, gender);
    }
}
