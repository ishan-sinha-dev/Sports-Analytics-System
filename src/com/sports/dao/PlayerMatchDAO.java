package com.sports.dao;

import com.sports.connector.DatabaseConnection;
import java.sql.*;

public class PlayerMatchDAO {
    public boolean insertPlayerMatch(int playerID, int matchID) throws SQLException {
        String query = "INSERT INTO PlayerMatches (PlayerID, MatchID) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, playerID);
            stmt.setInt(2, matchID);
            return stmt.executeUpdate() > 0;
        }
    }
}