package com.sports.model;


/**
 * Entity class for Team table
 */
public class Team {
    private int teamID;
    private String name;
    private int squadSize;
    private String owner;
    
    public Team() {
    }
    
    public Team(int teamID, String name, int squadSize, String owner) {
        this.teamID = teamID;
        this.name = name;
        this.squadSize = squadSize;
        this.owner = owner;
    }
    
    // Getter and Setter methods
    
    public int getTeamID() {
        return teamID;
    }
    
    public void setTeamID(int teamID) {
        this.teamID = teamID;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public int getSquadSize() {
        return squadSize;
    }
    
    public void setSquadSize(int squadSize) {
        this.squadSize = squadSize;
    }
    
    public String getOwner() {
        return owner;
    }
    
    public void setOwner(String owner) {
        this.owner = owner;
    }
    
    @Override
    public String toString() {
        return "Team{" +
                "teamID=" + teamID +
                ", name='" + name + '\'' +
                ", squadSize=" + squadSize +
                ", owner='" + owner + '\'' +
                '}';
    }
}