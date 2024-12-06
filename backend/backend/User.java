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
public class User {
    private String userId;
    private String email;
    private String username;
    private String password;
    private String dateOfBirth;
    private String gender;
    private String status;
    private String profilePhotoPath;
    private String coverPhotoPath;
    private String bio;
    private List<String> friends;

    public User(String userId, String email, String username, String password, String dateOfBirth, String gender, String status, String profilePhotoPath, String coverPhotoPath, String bio, List<String> friends) {
        this.userId = UUID.randomUUID().toString(); //generating unique id for user
        this.email = email;
        this.username = username;
        this.password=password;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.status = status="offline";
        this.profilePhotoPath=profilePhotoPath;
        this.coverPhotoPath=coverPhotoPath;
        this.bio=bio;
        this.friends=friends;
    }
    
    public User(){
        
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProfilePhotoPath() {
        return profilePhotoPath;
    }

    public void setProfilePhotoPath(String profilePhotoPath) {
        this.profilePhotoPath = profilePhotoPath;
    }

    public String getCoverPhotoPath() {
        return coverPhotoPath;
    }

    public void setCoverPhotoPath(String coverPhotoPath) {
        this.coverPhotoPath = coverPhotoPath;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public java.util.List<String> getFriends() {
        return friends;
    }

    public void setFriends(java.util.List<String> friends) {
        this.friends = friends;
    }
    
    // method to add friend
    public void addFriend(String frirndId){
        friends.add(frirndId);
    }
    
    // method to remove friend
    public void removeFriend(String friendId){
        friends.remove(friendId);
    }
    
    @Override
    public String toString() {
        return "User{" + "userId=" + userId + ", username=" + username + ", email=" + email + ", Password=" + password + ", profilePhotoPath=" + profilePhotoPath + ", coverPhotoPath=" + coverPhotoPath + ", bio=" + bio + ", status=" + status + ", friends=" + friends + '}';
    }
}
