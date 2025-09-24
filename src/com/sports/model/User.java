package com.sports.model;

/**
 * Entity class for User table
 */
public class User {
    private int userID;
    private String firstName;
    private String lastName;
    private String emailID;
    private String password;
    private String role;
    
    public User() {
    }
    
    public User(int userID, String firstName, String lastName, String emailID, String password, String role) {
        this.userID = userID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.emailID = emailID;
        this.password = password;
        this.role = role;
    }
    
    // Getter and Setter methods
    
    public int getUserID() {
        return userID;
    }
    
    public void setUserID(int userID) {
        this.userID = userID;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    public String getEmailID() {
        return emailID;
    }
    
    public void setEmailID(String emailID) {
        this.emailID = emailID;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userID=" + userID +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", emailID='" + emailID + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}