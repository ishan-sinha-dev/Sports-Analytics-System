package com.sports.dao;

import com.sports.model.Match;
import com.sports.connector.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class MatchDAO {
    public List<Match> getAllMatches() throws SQLException {
        List<Match> matches = new ArrayList<>();
        String query = "SELECT * FROM MATCHES";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Match match = new Match();
                match.setMatchID(rs.getInt("MatchID"));
                match.setDate(rs.getDate("Date"));
                match.setScore(rs.getString("Score"));
                match.setResult(rs.getString("Result"));
                match.setTeam1ID(rs.getInt("Team1ID"));
                match.setTeam2ID(rs.getInt("Team2ID"));
                match.setTournamentID(rs.getInt("TournamentID"));
                matches.add(match);
            }
        }
        return matches;
    }

    public boolean insertMatch(Match match) throws SQLException {
        String query = "INSERT INTO MATCHES (MatchID, Date, Score, Result, Team1ID, Team2ID, TournamentID) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, match.getMatchID());
            stmt.setDate(2, match.getDate());
            stmt.setString(3, match.getScore());
            stmt.setString(4, match.getResult());
            stmt.setInt(5, match.getTeam1ID());
            stmt.setInt(6, match.getTeam2ID());
            stmt.setInt(7, match.getTournamentID());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateMatch(Match match) throws SQLException {
        String query = "UPDATE MATCHES SET Date = ?, Score = ?, Result = ?, Team1ID = ?, Team2ID = ?, TournamentID = ? WHERE MatchID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setDate(1, match.getDate());
            stmt.setString(2, match.getScore());
            stmt.setString(3, match.getResult());
            stmt.setInt(4, match.getTeam1ID());
            stmt.setInt(5, match.getTeam2ID());
            stmt.setInt(6, match.getTournamentID());
            stmt.setInt(7, match.getMatchID());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteMatch(int matchID) throws SQLException {
        String query = "DELETE FROM MATCHES WHERE MatchID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, matchID);
            return stmt.executeUpdate() > 0;
        }
    }
}
