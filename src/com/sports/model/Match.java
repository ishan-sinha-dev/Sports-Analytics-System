package com.sports.model;

import javafx.beans.property.*;
import java.sql.Date;

public class Match {

    private final IntegerProperty matchID;
    private final ObjectProperty<Date> date;
    private final StringProperty score;
    private final StringProperty result;
    private final IntegerProperty team1ID;
    private final IntegerProperty team2ID;
    private final IntegerProperty tournamentID;

    public Match() {
        this.matchID = new SimpleIntegerProperty();
        this.date = new SimpleObjectProperty<>();
        this.score = new SimpleStringProperty();
        this.result = new SimpleStringProperty();
        this.team1ID = new SimpleIntegerProperty();
        this.team2ID = new SimpleIntegerProperty();
        this.tournamentID = new SimpleIntegerProperty();
    }

    // Getters and Setters

    public int getMatchID() {
        return matchID.get();
    }

    public void setMatchID(int matchID) {
        this.matchID.set(matchID);
    }

    public IntegerProperty matchIDProperty() {
        return matchID;
    }

    public Date getDate() {
        return date.get();
    }

    public void setDate(Date date) {
        this.date.set(date);
    }

    public ObjectProperty<Date> dateProperty() {
        return date;
    }

    public String getScore() {
        return score.get();
    }

    public void setScore(String score) {
        this.score.set(score);
    }

    public StringProperty scoreProperty() {
        return score;
    }

    public String getResult() {
        return result.get();
    }

    public void setResult(String result) {
        this.result.set(result);
    }

    public StringProperty resultProperty() {
        return result;
    }

    public int getTeam1ID() {
        return team1ID.get();
    }

    public void setTeam1ID(int team1ID) {
        this.team1ID.set(team1ID);
    }

    public IntegerProperty team1IDProperty() {
        return team1ID;
    }

    public int getTeam2ID() {
        return team2ID.get();
    }

    public void setTeam2ID(int team2ID) {
        this.team2ID.set(team2ID);
    }

    public IntegerProperty team2IDProperty() {
        return team2ID;
    }

    public int getTournamentID() {
        return tournamentID.get();
    }

    public void setTournamentID(int tournamentID) {
        this.tournamentID.set(tournamentID);
    }

    public IntegerProperty tournamentIDProperty() {
        return tournamentID;
    }

    @Override
    public String toString() {
        return "Match{" +
                "matchID=" + matchID +
                ", date=" + date +
                ", score='" + score + '\'' +
                ", result='" + result + '\'' +
                ", team1ID=" + team1ID +
                ", team2ID=" + team2ID +
                ", tournamentID=" + tournamentID +
                '}';
    }
}