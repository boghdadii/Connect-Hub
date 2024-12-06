/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import javax.swing.JOptionPane;

/**
 *
 * @author Hello
 */
public class ControlUser {

    private AuthenticationService authenticationService;
    private UserRepo userRepository;
    private List<User> users;

    public ControlUser(AuthenticationService authenticationService, UserRepo userRepository) throws IOException {
        this.authenticationService = authenticationService;
        this.userRepository = userRepository;
        this.users = userRepository.getAllUsers();
    }

    public boolean signup(String email, String username, String password, String confirmPassword, String dateOfBirth, String gender) throws IOException, Exception {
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
            return false;
        }

        // Hash the password
        String hashedPassword;
        try {
            hashedPassword = PasswordUtil.hashPassword(password);
        } catch (NoSuchAlgorithmException e) {
            JOptionPane.showMessageDialog(null, "Error hashing password.");
            return false;
        }

        // Use the UserFactory to create a new User object
        User newUser = UserFactory.createUser(email, username, hashedPassword, dateOfBirth, gender);

        users.add(newUser);
        userRepository.saveUser(newUser); // Save the new user to the repository
        JOptionPane.showMessageDialog(null, "Signup successful!");
        return true;
    }

    public boolean login(String email, String password) throws IOException {
        // Validate email and password format
        if (!Validations.validateEmailFormat(email)) {
            JOptionPane.showMessageDialog(null, "Invalid email format.");
            return false;
        }
        if (!Validations.validatePassword(password)) {
            JOptionPane.showMessageDialog(null, "Invalid password format.");
            return false;
        }

        try {
            // Hash the input password
            String hashedPassword = PasswordUtil.hashPassword(password);

            // Retrieve user by email
            User user = users.stream().filter(u -> u.getEmail().equals(email)).findFirst().orElse(null);

            // Authenticate user with the hashed password
            if (user != null && user.getPassword().equals(hashedPassword)) {
                JOptionPane.showMessageDialog(null, "Login successful!");
                user.setStatus("online");
                userRepository.saveUser(user); // Update user status
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "An error occurred during login.");
            return false;
        }

        JOptionPane.showMessageDialog(null, "Invalid credentials.");
        return false;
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
