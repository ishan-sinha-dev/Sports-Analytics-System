package com.sports.model;

/**
 * Entity class for Coach table, extends User
 */
public class Coach extends User {
    private int teamAssigned;
    private int experience;

    public Coach() {
        super();
    }

    public Coach(int userID, String firstName, String lastName, String emailID,
            String password, String role, int teamAssigned, int experience) {
        super(userID, firstName, lastName, emailID, password, role);
        this.teamAssigned = teamAssigned;
        this.experience = experience;
    }

    // Getter and Setter methods

    public int getTeamAssigned() {
        return teamAssigned;
    }

    public void setTeamAssigned(int teamAssigned) {
        this.teamAssigned = teamAssigned;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    @Override
    public String toString() {
        return "Coach{" +
                "userID=" + getUserID() +
                ", firstName='" + getFirstName() + '\'' +
                ", lastName='" + getLastName() + '\'' +
                ", emailID='" + getEmailID() + '\'' +
                ", role='" + getRole() + '\'' +
                ", teamAssigned=" + teamAssigned +
                ", experience=" + experience +
                '}';
    }
}