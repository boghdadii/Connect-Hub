/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.swing.JOptionPane;

/**
 *
 * @author Hello
 */
public class ControlUser {

    private AuthenticationService authenticationService;
    private UserRepo userRepository;
    private List<User> users;

    public ControlUser(AuthenticationService authenticationService, UserRepo userRepository) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.users = userRepository.getAllUsers();
    }

    public boolean signup(String email, String username, String password, String confirmPassword, String dateOfBirth, String gender) throws IOException {
        if (!Validations.validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format.");
            return false;
        }
        
        if (!Validations.validatePassword(password)) {
            JOptionPane.showMessageDialog(null, "Password must be at least 8 characters long, containing one alphabet and one special character.");
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(null, "Passwords do not match.");
            return false;
        }
        
        if (users.stream().anyMatch(user -> user.getEmail().equals(email))) {
            JOptionPane.showMessageDialog(null, "Email already exists.");
            return false; // Email already exists
        }
         
         // Use the UserFactory to create a new User object
        User newUser = UserFactory.createUser(
                UUID.randomUUID().toString(),  // Unique user ID
                email,
                username,
                password,
                dateOfBirth,
                gender,
                "offline", // Default status
                "", // Default profile photo path
                "", // Default cover photo path
                "", // Default bio
                new ArrayList<>() // Default empty friends list
        );

        users.add(newUser);
        userRepository.saveUser(newUser); // Save the new user to the repository
        JOptionPane.showMessageDialog(null, "Signup successful!");
        return true; 
    }
    
    public boolean login(String email, String password) throws IOException {
        if (!Validations.validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format.");
            return false;
        }

        if (!Validations.validatePassword(password)) {
            JOptionPane.showMessageDialog(null, "Invalid password format.");
            return false;
        }
        
        User user = users.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);
        if (user != null && authenticationService.authenticate(password, user.getPassword())) {
            JOptionPane.showMessageDialog(null, "Login successful!");
            user.setStatus("online");
            userRepository.saveUser(user); // Update the user's status in the repository
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Invalid credentials.");
            return false;
        }
    }
    
    public void logout(String email) throws IOException {
        User user = users.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);
        if (user != null) {
            user.setStatus("offline");
            userRepository.saveUser(user); // Update the user's status in the repository
        }
    }
    
    public User getUserByEmail(String email) {
        return users.stream().filter(user -> user.getEmail().equals(email)).findFirst().orElse(null);
    } 
}