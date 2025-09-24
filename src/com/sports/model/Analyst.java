package com.sports.model;

/**
 * Entity class for Analyst table, extends User
 */
public class Analyst extends User {
    private String areaOfExpertise;

    public Analyst() {
        super();
    }

    public Analyst(int userID, String firstName, String lastName, String emailID,
            String password, String role, String areaOfExpertise) {
        super(userID, firstName, lastName, emailID, password, role);
        this.areaOfExpertise = areaOfExpertise;
    }

    // Getter and Setter methods

    public String getAreaOfExpertise() {
        return areaOfExpertise;
    }

    public void setAreaOfExpertise(String areaOfExpertise) {
        this.areaOfExpertise = areaOfExpertise;
    }

    @Override
    public String toString() {
        return "Analyst{" +
                "userID=" + getUserID() +
                ", firstName='" + getFirstName() + '\'' +
                ", lastName='" + getLastName() + '\'' +
                ", emailID='" + getEmailID() + '\'' +
                ", role='" + getRole() + '\'' +
                ", areaOfExpertise='" + areaOfExpertise + '\'' +
                '}';
    }
}