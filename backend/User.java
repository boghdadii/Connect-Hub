/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package backend;

import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonProperty;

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

    public User(String userId, String email, String username, String password, String dateOfBirth, String gender) {
        this.userId = UUID.randomUUID().toString(); //generating unique id for user
        this.email = email;
        this.username = username;
        this.password=password;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.status = status="offline";
    }
    
    public User(){
        this.userId=null;
        this.email="";
        this.username="";
        this.password="";
        this.dateOfBirth="";
        this.gender="";
        this.status="offline";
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
}
