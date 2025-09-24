package com.sports.model;

import java.sql.Date;

/**
 * Entity class for Achievement table
 */
public class Achievement {
    private int playerID;
    private int teamID;
    private Date date;
    private String description;
    private int noOfAchievements;
    
    public Achievement() {
    }
    
    public Achievement(int playerID, int teamID, Date date, String description, int noOfAchievements) {
        this.playerID = playerID;
        this.teamID = teamID;
        this.date = date;
        this.description = description;
        this.noOfAchievements = noOfAchievements;
    }
    
    // Getter and Setter methods
    
    public int getPlayerID() {
        return playerID;
    }
    
    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }
    
    public int getTeamID() {
        return teamID;
    }
    
    public void setTeamID(int teamID) {
        this.teamID = teamID;
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getNoOfAchievements() {
        return noOfAchievements;
    }
    
    public void setNoOfAchievements(int noOfAchievements) {
        this.noOfAchievements = noOfAchievements;
    }
    
    @Override
    public String toString() {
        return "Achievement{" +
                "playerID=" + playerID +
                ", teamID=" + teamID +
                ", date=" + date +
                ", description='" + description + '\'' +
                ", noOfAchievements=" + noOfAchievements +
                '}';
    }
}