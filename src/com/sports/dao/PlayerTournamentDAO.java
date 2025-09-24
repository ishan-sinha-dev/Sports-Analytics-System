package com.sports.dao;

import com.sports.connector.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;


public class PlayerTournamentDAO {
    public boolean insertPlayerTournament(int playerID, int tournamentID) throws SQLException {
        String query = "INSERT INTO PlayerTournaments (PlayerID, TournamentID) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, playerID);
            stmt.setInt(2, tournamentID);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deletePlayerTournaments(int playerID) throws SQLException {
        String query = "DELETE FROM PlayerTournaments WHERE PlayerID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, playerID);
            return stmt.executeUpdate() >= 0; // Return true even if no records were deleted
        }
    }
}