package com.sports.dao;

import com.sports.model.Coach;
import com.sports.connector.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class CoachDAO {

    public List<Coach> getAllCoaches() throws SQLException {
        List<Coach> coaches = new ArrayList<>();
        String query = "SELECT * FROM COACH";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Coach coach = new Coach();
                coach.setUserID(rs.getInt("UserID"));
                coach.setExperience(rs.getInt("Experience"));
                coach.setTeamAssigned(rs.getInt("TeamAssigned"));
                coaches.add(coach);
            }
        }
        return coaches;
    }

    public boolean insertCoach(Coach coach) throws SQLException {
        String query = "INSERT INTO COACH (UserID, Experience, TeamAssigned) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, coach.getUserID());
            stmt.setInt(2, coach.getExperience());
            stmt.setInt(3, coach.getTeamAssigned());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteCoach(int userID) throws SQLException {
        String query = "DELETE FROM COACH WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userID);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateCoach(Coach coach) throws SQLException {
        String query = "UPDATE COACH SET Experience = ?, TeamAssigned = ? WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, coach.getExperience());
            stmt.setInt(2, coach.getTeamAssigned());
            stmt.setInt(3, coach.getUserID());
            return stmt.executeUpdate() > 0;
        }
    }
}
