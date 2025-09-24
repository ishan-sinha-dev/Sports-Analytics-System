package com.sports.model;

/**
 * Entity class for PlayerTournaments table
 */
public class PlayerTournament {
    private int playerID;
    private int tournamentID;
    
    public PlayerTournament() {
    }
    
    public PlayerTournament(int playerID, int tournamentID) {
        this.playerID = playerID;
        this.tournamentID = tournamentID;
    }
    
    // Getter and Setter methods
    
    public int getPlayerID() {
        return playerID;
    }
    
    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }
    
    public int getTournamentID() {
        return tournamentID;
    }
    
    public void setTournamentID(int tournamentID) {
        this.tournamentID = tournamentID;
    }
    
    @Override
    public String toString() {
        return "PlayerTournament{" +
                "playerID=" + playerID +
                ", tournamentID=" + tournamentID +
                '}';
    }
}