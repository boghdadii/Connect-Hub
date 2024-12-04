/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.util.Map;
import javax.swing.JOptionPane;

/**
 *
 * @author Hello
 */
public class ControlUser {

    private AuthenticationService authenticationService;
    private UserRepo userRepository;
    private Map<String, User> users;

    public ControlUser(AuthenticationService authenticationService, UserRepo userRepository) {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.users = userRepository.loadUsers();
    }

    public boolean signup(String email, String username, String password, String confirmPassword, String dateOfBirth, String gender) {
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
        
        if (users.values().stream().anyMatch(user -> user.getEmail().equals(email))) {
            JOptionPane.showMessageDialog(null, "Email already exists.");
            return false; // Email already exists
        }
         
        User newUser = UserFactory.createUser(email, username, password, dateOfBirth, gender);
        users.put(newUser.getUserId(), newUser);
        userRepository.saveUsers(users);
        JOptionPane.showMessageDialog(null, "Signup successful!");
        return true; 
    }
    
    public boolean login(String email, String password) {
        if (!Validations.validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format.");
            return false;
        }

        if (!Validations.validatePassword(password)) {
            JOptionPane.showMessageDialog(null, "Invalid password format.");
            return false;
        }
        
        User user = users.values().stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);
        if (user != null && user.getPassword().equals(password)) {
            JOptionPane.showMessageDialog(null, "Login successful!");
            user.setStatus("online");
            userRepository.saveUsers(users);
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Invalid credentials.");
            return false;
        }
    }
    
    public void logout(String email) {
        User user = users.values().stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);
        if (user != null) {
            user.setStatus("offline");
            userRepository.saveUsers(users);
        }
    }
    
    public User getUserByEmail(String email) {
        return users.values().stream().filter(user -> user.getEmail().equals(email)).findFirst().orElse(null);
    } 
}