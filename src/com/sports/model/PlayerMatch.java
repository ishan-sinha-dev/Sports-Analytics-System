package com.sports.model;

/**
 * Entity class for PlayerMatches table
 */
public class PlayerMatch {
    private int playerID;
    private int matchID;
    
    public PlayerMatch() {
    }
    
    public PlayerMatch(int playerID, int matchID) {
        this.playerID = playerID;
        this.matchID = matchID;
    }
    
    // Getter and Setter methods
    
    public int getPlayerID() {
        return playerID;
    }
    
    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }
    
    public int getMatchID() {
        return matchID;
    }
    
    public void setMatchID(int matchID) {
        this.matchID = matchID;
    }
    
    @Override
    public String toString() {
        return "PlayerMatch{" +
                "playerID=" + playerID +
                ", matchID=" + matchID +
                '}';
    }
}