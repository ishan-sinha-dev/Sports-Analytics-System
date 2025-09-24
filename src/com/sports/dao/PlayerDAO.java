package com.sports.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.sports.model.Player;
import com.sports.connector.DatabaseConnection;
import com.sports.dao.AchievementDAO;
import com.sports.dao.PlayerTournamentDAO;

public class PlayerDAO {

    private final AchievementDAO achievementDAO = new AchievementDAO();
    private final PlayerTournamentDAO playerTournamentDAO = new PlayerTournamentDAO();

    public List<Player> getAllPlayers() throws SQLException {
        List<Player> players = new ArrayList<>();
        String query = "SELECT p.PlayerID, p.Name, p.Age, p.Role, p.Ranking, p.TeamID, t.name as TeamName " +
                       "FROM PLAYER p JOIN TEAM t ON p.TeamID = t.TeamID";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Player player = new Player();
                player.setPlayerID(rs.getInt("PlayerID"));
                player.setName(rs.getString("Name"));
                player.setAge(rs.getInt("Age"));
                player.setRole(rs.getString("Role"));
                player.setRanking(rs.getInt("Ranking"));
                player.setTeamID(rs.getInt("TeamID"));
                player.setTeamName(rs.getString("TeamName")); // Set team name

                players.add(player);
            }
        }

        return players;
    }
    
    public Player getPlayerById(int playerID) throws SQLException {
        String query = "SELECT PlayerID, Name, Age, Role, Ranking, TeamID FROM PLAYER WHERE PlayerID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, playerID);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Player player = new Player();
                    player.setPlayerID(rs.getInt("PlayerID"));
                    player.setName(rs.getString("Name"));
                    player.setAge(rs.getInt("Age"));
                    player.setRole(rs.getString("Role"));
                    player.setRanking(rs.getInt("Ranking"));
                    player.setTeamID(rs.getInt("TeamID"));
                    
                    return player;
                }
            }
        }
        
        return null;
    }
    
    public boolean insertPlayer(Player player) throws SQLException {
        String query = "INSERT INTO PLAYER (PlayerID, Name, Age, Role, Ranking, TeamID) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, player.getPlayerID());
            stmt.setString(2, player.getName());
            stmt.setInt(3, player.getAge());
            stmt.setString(4, player.getRole());
            stmt.setInt(5, player.getRanking());
            stmt.setInt(6, player.getTeamID());
            
            return stmt.executeUpdate() > 0;
        }
    }
    
    public boolean updatePlayer(Player player, int oldPlayerID) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Check if we're updating the ID
            boolean isUpdatingID = player.getPlayerID() != oldPlayerID;

            if (isUpdatingID) {
                // First update achievements
                String updateAchievements = "UPDATE ACHIEVEMENTS SET PlayerID = ? WHERE PlayerID = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateAchievements)) {
                    stmt.setInt(1, player.getPlayerID());
                    stmt.setInt(2, oldPlayerID);
                    stmt.executeUpdate();
                }

                // Then update tournament records
                String updateTournaments = "UPDATE PlayerTournaments SET PlayerID = ? WHERE PlayerID = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateTournaments)) {
                    stmt.setInt(1, player.getPlayerID());
                    stmt.setInt(2, oldPlayerID);
                    stmt.executeUpdate();
                }

                // Then update matches
                String updateMatches = "UPDATE PlayerMatches SET PlayerID = ? WHERE PlayerID = ?";
                try (PreparedStatement stmt = conn.prepareStatement(updateMatches)) {
                    stmt.setInt(1, player.getPlayerID());
                    stmt.setInt(2, oldPlayerID);
                    stmt.executeUpdate();
                }
            }

            // Finally update the player
            String query;
            if (isUpdatingID) {
                query = "UPDATE PLAYER SET PlayerID = ?, Name = ?, Age = ?, Role = ?, Ranking = ?, TeamID = ? WHERE PlayerID = ?";
            } else {
                query = "UPDATE PLAYER SET Name = ?, Age = ?, Role = ?, Ranking = ?, TeamID = ? WHERE PlayerID = ?";
            }

            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                int paramIndex = 1;
                if (isUpdatingID) {
                    stmt.setInt(paramIndex++, player.getPlayerID());
                }
                stmt.setString(paramIndex++, player.getName());
                stmt.setInt(paramIndex++, player.getAge());
                stmt.setString(paramIndex++, player.getRole());
                stmt.setInt(paramIndex++, player.getRanking());
                stmt.setInt(paramIndex++, player.getTeamID());
                stmt.setInt(paramIndex, oldPlayerID);
                
                int result = stmt.executeUpdate();
                conn.commit();
                return result > 0;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    public boolean deletePlayer(int playerID) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // First delete achievements
            achievementDAO.deleteAchievementsByPlayer(playerID);

            // Then delete tournament records
            playerTournamentDAO.deletePlayerTournaments(playerID);

            // Finally delete the player
            String query = "DELETE FROM PLAYER WHERE PlayerID = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, playerID);
                int result = stmt.executeUpdate();
                conn.commit();
                return result > 0;
            }
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    public List<Player> getPlayersByRankingAbove(int ranking) throws SQLException {
        List<Player> players = new ArrayList<>();
        String query = "SELECT PlayerID, Name, Age, Role, Ranking, TeamID FROM PLAYER WHERE Ranking > ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, ranking);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Player player = new Player();
                    player.setPlayerID(rs.getInt("PlayerID"));
                    player.setName(rs.getString("Name"));
                    player.setAge(rs.getInt("Age"));
                    player.setRole(rs.getString("Role"));
                    player.setRanking(rs.getInt("Ranking"));
                    player.setTeamID(rs.getInt("TeamID"));
                    
                    players.add(player);
                }
            }
        }
        
        return players;
    }

    public List<Player> getPlayersByFilter(String tournament, String team) throws SQLException {
        List<Player> players = new ArrayList<>();
        String query = "SELECT DISTINCT p.PlayerID, p.Name, p.Age, p.Role, p.Ranking, p.TeamID, t.Name as TeamName " +
                       "FROM PLAYER p " +
                       "JOIN TEAM t ON p.TeamID = t.TeamID " +
                       "JOIN PlayerTournaments pt ON p.PlayerID = pt.PlayerID " +
                       "JOIN Tournament tour ON pt.TournamentID = tour.TournamentID " +
                       "WHERE (? IS NULL OR tour.Name = ?) " +
                       "AND (? IS NULL OR t.Name = ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, tournament);
            stmt.setString(2, tournament);
            stmt.setString(3, team);
            stmt.setString(4, team);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Player player = new Player();
                    player.setPlayerID(rs.getInt("PlayerID"));
                    player.setName(rs.getString("Name"));
                    player.setAge(rs.getInt("Age"));
                    player.setRole(rs.getString("Role"));
                    player.setRanking(rs.getInt("Ranking"));
                    player.setTeamID(rs.getInt("TeamID"));
                    player.setTeamName(rs.getString("TeamName"));
                    
                    // Calculate statistics for this player
                    calculatePlayerStatistics(player);
                    
                    players.add(player);
                }
            }
        }
        
        return players;
    }
    
    private void calculatePlayerStatistics(Player player) throws SQLException {
        String query = "SELECT " +
                      "COUNT(DISTINCT m.MatchID) as matches, " +
                      "SUM(pm.Runs) as total_runs, " +
                      "SUM(pm.Wickets) as total_wickets, " +
                      "SUM(pm.BallsFaced) as balls_faced, " +
                      "SUM(pm.BallsBowled) as balls_bowled, " +
                      "SUM(pm.RunsConceded) as runs_conceded " +
                      "FROM PlayerMatches pm " +
                      "JOIN Match m ON pm.MatchID = m.MatchID " +
                      "WHERE pm.PlayerID = ?";
                      
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, player.getPlayerID());
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    int matches = rs.getInt("matches");
                    int totalRuns = rs.getInt("total_runs");
                    int totalWickets = rs.getInt("total_wickets");
                    int ballsFaced = rs.getInt("balls_faced");
                    int ballsBowled = rs.getInt("balls_bowled");
                    int runsConceded = rs.getInt("runs_conceded");
                    
                    // Calculate batting average
                    double battingAvg = ballsFaced > 0 ? (double) totalRuns / ballsFaced * 100.0 : 0.0;
                    
                    // Calculate bowling average
                    double bowlingAvg = totalWickets > 0 ? (double) runsConceded / totalWickets : 0.0;
                    
                    // Calculate strike rate
                    double strikeRate = ballsFaced > 0 ? (double) totalRuns / ballsFaced * 100.0 : 0.0;
                    
                    // Calculate economy rate
                    double economyRate = ballsBowled > 0 ? (double) runsConceded / (ballsBowled / 6.0) : 0.0;
                    
                    // Store these statistics in the player object
                    // Note: These would typically be stored in a Performance object or similar
                    // For now, we'll just keep them in memory
                }
            }
        }
    }
}