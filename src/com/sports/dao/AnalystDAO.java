package com.sports.dao;

import com.sports.model.Analyst;
import com.sports.connector.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class AnalystDAO {
    public List<Analyst> getAllAnalysts() throws SQLException {
        List<Analyst> analysts = new ArrayList<>();
        String query = "SELECT * FROM ANALYST";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Analyst analyst = new Analyst();
                analyst.setUserID(rs.getInt("UserID"));
                analyst.setAreaOfExpertise(rs.getString("AreaOfExpertise"));
                analysts.add(analyst);
            }
        }
        return analysts;
    }

    public boolean insertAnalyst(Analyst analyst) throws SQLException {
        String query = "INSERT INTO ANALYST (UserID, AreaOfExpertise) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, analyst.getUserID());
            stmt.setString(2, analyst.getAreaOfExpertise());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteAnalyst(int userID) throws SQLException {
        String query = "DELETE FROM ANALYST WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userID);
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updateAnalyst(Analyst analyst) throws SQLException {
        String query = "UPDATE ANALYST SET AreaOfExpertise = ? WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, analyst.getAreaOfExpertise());
            stmt.setInt(2, analyst.getUserID());
            return stmt.executeUpdate() > 0;
        }
    }
}