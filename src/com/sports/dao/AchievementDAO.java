package com.sports.dao;

import com.sports.connector.DatabaseConnection;
import com.sports.model.Achievement;

import java.sql.*;
import java.util.*;

public class AchievementDAO {

    public List<Achievement> getAchievementsByPlayer(int playerID) throws SQLException {
        List<Achievement> achievements = new ArrayList<>();
        String query = "SELECT * FROM ACHIEVEMENTS WHERE PlayerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, playerID);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    achievements.add(mapResultSetToAchievement(rs));
                }
            }
        }
        return achievements;
    }

    public List<Achievement> getAllAchievements() throws SQLException {
        List<Achievement> achievements = new ArrayList<>();
        String query = "SELECT * FROM ACHIEVEMENTS";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                achievements.add(mapResultSetToAchievement(rs));
            }
        }
        return achievements;
    }

    public boolean insertAchievement(Achievement achievement) throws SQLException {
        String query = "INSERT INTO ACHIEVEMENTS (PlayerID, TeamID, Date, Description, NoOfAchievements) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, achievement.getPlayerID());
            stmt.setInt(2, achievement.getTeamID());
            stmt.setDate(3, achievement.getDate());
            stmt.setString(4, achievement.getDescription());
            stmt.setInt(5, achievement.getNoOfAchievements());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateAchievement(Achievement achievement) throws SQLException {
        String query = "UPDATE ACHIEVEMENTS SET TeamID = ?, Date = ?, Description = ?, NoOfAchievements = ? WHERE PlayerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, achievement.getTeamID());
            stmt.setDate(2, achievement.getDate());
            stmt.setString(3, achievement.getDescription());
            stmt.setInt(4, achievement.getNoOfAchievements());
            stmt.setInt(5, achievement.getPlayerID());

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteAchievementsByPlayer(int playerID) throws SQLException {
        String query = "DELETE FROM ACHIEVEMENTS WHERE PlayerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setInt(1, playerID);
            return stmt.executeUpdate() >= 0;
        }
    }

    public List<Achievement> searchAchievements(String filter, String keyword) throws SQLException {
        List<Achievement> achievements = new ArrayList<>();
        String query = buildSearchQuery(filter);

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            switch (filter) {
                case "Player ID":
                case "Team ID":
                    stmt.setInt(1, Integer.parseInt(keyword));
                    break;
                case "Description":
                    stmt.setString(1, "%" + keyword + "%");
                    break;
                default:
                    throw new IllegalArgumentException("Invalid filter type");
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    achievements.add(mapResultSetToAchievement(rs));
                }
            }
        }

        return achievements;
    }

    private String buildSearchQuery(String filter) {
        switch (filter) {
            case "Player ID":
                return "SELECT * FROM ACHIEVEMENTS WHERE PlayerID = ?";
            case "Team ID":
                return "SELECT * FROM ACHIEVEMENTS WHERE TeamID = ?";
            case "Description":
                return "SELECT * FROM ACHIEVEMENTS WHERE Description LIKE ?";
            default:
                throw new IllegalArgumentException("Unknown filter: " + filter);
        }
    }

    private Achievement mapResultSetToAchievement(ResultSet rs) throws SQLException {
        Achievement achievement = new Achievement();
        achievement.setPlayerID(rs.getInt("PlayerID"));
        achievement.setTeamID(rs.getInt("TeamID"));
        achievement.setDate(rs.getDate("Date"));
        achievement.setDescription(rs.getString("Description"));
        achievement.setNoOfAchievements(rs.getInt("NoOfAchievements"));
        return achievement;
    }
}
