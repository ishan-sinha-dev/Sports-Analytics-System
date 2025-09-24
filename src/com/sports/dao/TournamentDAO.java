package com.sports.dao;

import com.sports.connector.DatabaseConnection;
import com.sports.model.Tournament;
import java.sql.*;
import java.util.*;

public class TournamentDAO {
    public List<Tournament> getAllTournaments() throws SQLException {
        List<Tournament> tournaments = new ArrayList<>();
        String query = "SELECT * FROM TOURNAMENTS";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Tournament tournament = new Tournament();
                tournament.setTournamentID(rs.getInt("TournamentID"));
                tournament.setName(rs.getString("Name"));
                tournament.setLocation(rs.getString("Location"));
                tournament.setStartDate(rs.getDate("StartDate"));
                tournament.setEndDate(rs.getDate("EndDate"));
                tournaments.add(tournament);
            }
        }
        return tournaments;
    }

    public boolean insertTournament(Tournament tournament) throws SQLException {
        String query = "INSERT INTO TOURNAMENTS (TournamentID, Name, Location, StartDate, EndDate) " +
                      "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, tournament.getTournamentID());
            stmt.setString(2, tournament.getName());
            stmt.setString(3, tournament.getLocation());
            stmt.setDate(4, tournament.getStartDate());
            stmt.setDate(5, tournament.getEndDate());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateTournament(Tournament tournament) throws SQLException {
        String query = "UPDATE TOURNAMENTS SET Name = ?, Location = ?, StartDate = ?, EndDate = ? " +
                      "WHERE TournamentID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, tournament.getName());
            stmt.setString(2, tournament.getLocation());
            stmt.setDate(3, tournament.getStartDate());
            stmt.setDate(4, tournament.getEndDate());
            stmt.setInt(5, tournament.getTournamentID());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteTournament(int tournamentID) throws SQLException {
        String query = "DELETE FROM TOURNAMENTS WHERE TournamentID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, tournamentID);
            return stmt.executeUpdate() > 0;
        }
    }
}
