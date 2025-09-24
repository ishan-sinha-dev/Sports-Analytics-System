package com.sports.model;

import javafx.beans.property.*;

public class Player {
    private IntegerProperty playerID = new SimpleIntegerProperty();
    private StringProperty name = new SimpleStringProperty();
    private IntegerProperty age = new SimpleIntegerProperty();
    private StringProperty role = new SimpleStringProperty();
    private IntegerProperty ranking = new SimpleIntegerProperty();
    private IntegerProperty teamID = new SimpleIntegerProperty();
    private StringProperty teamName = new SimpleStringProperty();

    public int getPlayerID() { return playerID.get(); }
    public void setPlayerID(int value) { playerID.set(value); }
    public IntegerProperty playerIDProperty() { return playerID; }

    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }

    public int getAge() { return age.get(); }
    public void setAge(int value) { age.set(value); }
    public IntegerProperty ageProperty() { return age; }

    public String getRole() { return role.get(); }
    public void setRole(String value) { role.set(value); }
    public StringProperty roleProperty() { return role; }

    public int getRanking() { return ranking.get(); }
    public void setRanking(int value) { ranking.set(value); }
    public IntegerProperty rankingProperty() { return ranking; }

    public int getTeamID() { return teamID.get(); }
    public void setTeamID(int value) { teamID.set(value); }
    public IntegerProperty teamIDProperty() { return teamID; }

    public String getTeamName() { return teamName.get(); }
    public void setTeamName(String value) { teamName.set(value); }
    public StringProperty teamNameProperty() { return teamName; }
}
