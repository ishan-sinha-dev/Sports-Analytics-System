package com.sports.model;

import java.sql.Date;

/**
 * Entity class for Tournament table
 */
public class Tournament {
    private int tournamentID;
    private String name;
    private String location;
    private Date startDate;
    private Date endDate;
    
    public Tournament() {
    }
    
    public Tournament(int tournamentID, String name, String location, Date startDate, Date endDate) {
        this.tournamentID = tournamentID;
        this.name = name;
        this.location = location;
        this.startDate = startDate;
        this.endDate = endDate;
    }
    
    // Getter and Setter methods
    
    public int getTournamentID() {
        return tournamentID;
    }
    
    public void setTournamentID(int tournamentID) {
        this.tournamentID = tournamentID;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public Date getStartDate() {
        return startDate;
    }
    
    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }
    
    public Date getEndDate() {
        return endDate;
    }
    
    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }
    
    @Override
    public String toString() {
        return "Tournament{" +
                "tournamentID=" + tournamentID +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}