package com.sports.model;

/**
 * Entity class for Performance table
 */
public class Performance {
    private int playerID;
    private int matches;
    private int innings;
    private int runs;
    private int wickets;
    private double battingAverage;
    private double bowlingAverage;
    private double economyRate;
    private double battingStrikeRate;
    private double bowlingStrikeRate;
    
    public Performance() {
    }
    
    public Performance(int playerID, int matches, int innings, int runs, int wickets, 
                      double battingAverage, double bowlingAverage, double economyRate, 
                      double battingStrikeRate, double bowlingStrikeRate) {
        this.playerID = playerID;
        this.matches = matches;
        this.innings = innings;
        this.runs = runs;
        this.wickets = wickets;
        this.battingAverage = battingAverage;
        this.bowlingAverage = bowlingAverage;
        this.economyRate = economyRate;
        this.battingStrikeRate = battingStrikeRate;
        this.bowlingStrikeRate = bowlingStrikeRate;
    }
    
    // Getter and Setter methods
    
    public int getPlayerID() {
        return playerID;
    }
    
    public void setPlayerID(int playerID) {
        this.playerID = playerID;
    }
    
    public int getMatches() {
        return matches;
    }
    
    public void setMatches(int matches) {
        this.matches = matches;
    }
    
    public int getInnings() {
        return innings;
    }
    
    public void setInnings(int innings) {
        this.innings = innings;
    }
    
    public int getRuns() {
        return runs;
    }
    
    public void setRuns(int runs) {
        this.runs = runs;
    }
    
    public int getWickets() {
        return wickets;
    }
    
    public void setWickets(int wickets) {
        this.wickets = wickets;
    }
    
    public double getBattingAverage() {
        return battingAverage;
    }
    
    public void setBattingAverage(double battingAverage) {
        this.battingAverage = battingAverage;
    }
    
    public double getBowlingAverage() {
        return bowlingAverage;
    }
    
    public void setBowlingAverage(double bowlingAverage) {
        this.bowlingAverage = bowlingAverage;
    }
    
    public double getEconomyRate() {
        return economyRate;
    }
    
    public void setEconomyRate(double economyRate) {
        this.economyRate = economyRate;
    }
    
    public double getBattingStrikeRate() {
        return battingStrikeRate;
    }
    
    public void setBattingStrikeRate(double battingStrikeRate) {
        this.battingStrikeRate = battingStrikeRate;
    }
    
    public double getBowlingStrikeRate() {
        return bowlingStrikeRate;
    }
    
    public void setBowlingStrikeRate(double bowlingStrikeRate) {
        this.bowlingStrikeRate = bowlingStrikeRate;
    }
    
    @Override
    public String toString() {
        return "Performance{" +
                "playerID=" + playerID +
                ", matches=" + matches +
                ", innings=" + innings +
                ", runs=" + runs +
                ", wickets=" + wickets +
                ", battingAverage=" + battingAverage +
                ", bowlingAverage=" + bowlingAverage +
                ", economyRate=" + economyRate +
                ", battingStrikeRate=" + battingStrikeRate +
                ", bowlingStrikeRate=" + bowlingStrikeRate +
                '}';
    }
}