package com.sports.dao;

import com.sports.connector.DatabaseConnection;
import com.sports.model.Performance;
import java.sql.*;
import java.util.*;

public class PerformanceDAO {
    public List<Performance> getPerformanceByPlayer(int playerID) throws SQLException {
        List<Performance> performances = new ArrayList<>();
        String query = "SELECT * FROM PERFORMANCES WHERE PlayerID = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, playerID);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Performance perf = new Performance();
                    perf.setPlayerID(rs.getInt("PlayerID"));
                    perf.setMatches(rs.getInt("Matches"));
                    perf.setInnings(rs.getInt("Innings"));
                    perf.setRuns(rs.getInt("Runs"));
                    perf.setWickets(rs.getInt("Wickets"));
                    perf.setBattingAverage(rs.getDouble("BattingAverage"));
                    perf.setBowlingAverage(rs.getDouble("BowlingAverage"));
                    perf.setEconomyRate(rs.getDouble("EconomyRate"));
                    perf.setBattingStrikeRate(rs.getDouble("BattingStrikeRate"));
                    perf.setBowlingStrikeRate(rs.getDouble("BowlingStrikeRate"));
                    performances.add(perf);
                }
            }
        }
        return performances;
    }

    public boolean updatePerformance(Performance performance) throws SQLException {
        String query = "UPDATE PERFORMANCES SET Matches = ?, Innings = ?, Runs = ?, Wickets = ?, " +
                      "BattingAverage = ?, BowlingAverage = ?, EconomyRate = ?, " +
                      "BattingStrikeRate = ?, BowlingStrikeRate = ? WHERE PlayerID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, performance.getMatches());
            stmt.setInt(2, performance.getInnings());
            stmt.setInt(3, performance.getRuns());
            stmt.setInt(4, performance.getWickets());
            stmt.setDouble(5, performance.getBattingAverage());
            stmt.setDouble(6, performance.getBowlingAverage());
            stmt.setDouble(7, performance.getEconomyRate());
            stmt.setDouble(8, performance.getBattingStrikeRate());
            stmt.setDouble(9, performance.getBowlingStrikeRate());
            stmt.setInt(10, performance.getPlayerID());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deletePerformance(int playerID) throws SQLException {
        String query = "DELETE FROM PERFORMANCES WHERE PlayerID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, playerID);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean insertPerformance(Performance performance) throws SQLException {
        String query = "INSERT INTO PERFORMANCES (PlayerID, Matches, Innings, Runs, Wickets, " +
                      "BattingAverage, BowlingAverage, EconomyRate, BattingStrikeRate, BowlingStrikeRate) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, performance.getPlayerID());
            stmt.setInt(2, performance.getMatches());
            stmt.setInt(3, performance.getInnings());
            stmt.setInt(4, performance.getRuns());
            stmt.setInt(5, performance.getWickets());
            stmt.setDouble(6, performance.getBattingAverage());
            stmt.setDouble(7, performance.getBowlingAverage());
            stmt.setDouble(8, performance.getEconomyRate());
            stmt.setDouble(9, performance.getBattingStrikeRate());
            stmt.setDouble(10, performance.getBowlingStrikeRate());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public List<Performance> getAllPerformances() throws SQLException {
        List<Performance> performances = new ArrayList<>();
        String query = "SELECT * FROM PERFORMANCES";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Performance perf = new Performance();
                perf.setPlayerID(rs.getInt("PlayerID"));
                perf.setMatches(rs.getInt("Matches"));
                perf.setInnings(rs.getInt("Innings"));
                perf.setRuns(rs.getInt("Runs"));
                perf.setWickets(rs.getInt("Wickets"));
                perf.setBattingAverage(rs.getDouble("BattingAverage"));
                perf.setBowlingAverage(rs.getDouble("BowlingAverage"));
                perf.setEconomyRate(rs.getDouble("EconomyRate"));
                perf.setBattingStrikeRate(rs.getDouble("BattingStrikeRate"));
                perf.setBowlingStrikeRate(rs.getDouble("BowlingStrikeRate"));
                performances.add(perf);
            }
        }
        return performances;
    }
}