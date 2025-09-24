package com.sports.dao;

import com.sports.model.Team;
import com.sports.connector.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class TeamDAO {
    public List<Team> getAllTeams() throws SQLException {
        List<Team> teams = new ArrayList<>();
        String query = "SELECT * FROM TEAM";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Team team = new Team();
                team.setTeamID(rs.getInt("TeamID"));
                team.setName(rs.getString("Name"));
                team.setSquadSize(rs.getInt("SquadSize"));
                team.setOwner(rs.getString("Owner"));
                teams.add(team);
            }
        }
        return teams;
    }

    public boolean insertTeam(Team team) throws SQLException {
        String query = "INSERT INTO TEAM (TeamID, Name, SquadSize, Owner) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, team.getTeamID());
            stmt.setString(2, team.getName());
            stmt.setInt(3, team.getSquadSize());
            stmt.setString(4, team.getOwner());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateTeam(Team team) throws SQLException {
        String query = "UPDATE TEAM SET Name = ?, SquadSize = ?, Owner = ? WHERE TeamID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, team.getName());
            stmt.setInt(2, team.getSquadSize());
            stmt.setString(3, team.getOwner());
            stmt.setInt(4, team.getTeamID());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteTeam(int teamID) throws SQLException {
        String query = "DELETE FROM TEAM WHERE TeamID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, teamID);
            return stmt.executeUpdate() > 0;
        }
    }
}