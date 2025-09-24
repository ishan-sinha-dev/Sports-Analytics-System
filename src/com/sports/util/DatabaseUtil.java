package com.sports.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Utility class for database operations in the Sports Analytics System.
 */
public class DatabaseUtil {
    
    private static Connection connection;
    private static final String CONFIG_FILE = "config.properties";
    
    /**
     * Establishes a connection to the database using properties file
     * @return Connection object
     * @throws SQLException if connection cannot be established
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Properties props = new Properties();
                props.load(new FileInputStream(CONFIG_FILE));
                
                String url = props.getProperty("db.url");
                String user = props.getProperty("db.user");
                String password = props.getProperty("db.password");
                
                // Load the MySQL JDBC driver
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                // Create connection
                connection = DriverManager.getConnection(url, user, password);
            } catch (IOException e) {
                throw new SQLException("Could not load database configuration", e);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Database driver not found", e);
            }
        }
        return connection;
    }
    
    /**
     * Closes the database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    /**
     * Executes a query and returns the result set
     * @param query SQL query to execute
     * @param params Parameters to bind to the query
     * @return ResultSet containing query results
     * @throws SQLException if query execution fails
     */
    public static ResultSet executeQuery(String query, Object... params) throws SQLException {
        Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(query);
        
        // Set parameters if any
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
        }
        
        return stmt.executeQuery();
    }
    
    /**
     * Executes an update (INSERT, UPDATE, DELETE) and returns affected rows
     * @param query SQL query to execute
     * @param params Parameters to bind to the query
     * @return Number of affected rows
     * @throws SQLException if query execution fails
     */
    public static int executeUpdate(String query, Object... params) throws SQLException {
        Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(query);
        
        // Set parameters if any
        if (params != null) {
            for (int i = 0; i < params.length; i++) {
                stmt.setObject(i + 1, params[i]);
            }
        }
        
        return stmt.executeUpdate();
    }
    
    /**
     * Retrieves all players from the database
     * @return List of player data as Object arrays
     * @throws SQLException if query execution fails
     */
    public static List<Object[]> getAllPlayers() throws SQLException {
        List<Object[]> players = new ArrayList<>();
        String query = "SELECT p.PlayerID, p.Name, p.Age, p.Role, p.Ranking, t.Name as TeamName " +
                       "FROM PLAYER p LEFT JOIN TEAM t ON p.TeamID = t.TeamID";
        
        try (ResultSet rs = executeQuery(query)) {
            while (rs.next()) {
                Object[] player = new Object[6];
                player[0] = rs.getInt("PlayerID");
                player[1] = rs.getString("Name");
                player[2] = rs.getInt("Age");
                player[3] = rs.getString("Role");
                player[4] = rs.getInt("Ranking");
                player[5] = rs.getString("TeamName");
                players.add(player);
            }
        }
        
        return players;
    }
    
    /**
     * Retrieves all teams from the database
     * @return List of team data as Object arrays
     * @throws SQLException if query execution fails
     */
    public static List<Object[]> getAllTeams() throws SQLException {
        List<Object[]> teams = new ArrayList<>();
        String query = "SELECT TeamID, Name, SquadSize, Owner FROM TEAM";
        
        try (ResultSet rs = executeQuery(query)) {
            while (rs.next()) {
                Object[] team = new Object[4];
                team[0] = rs.getInt("TeamID");
                team[1] = rs.getString("Name");
                team[2] = rs.getInt("SquadSize");
                team[3] = rs.getString("Owner");
                teams.add(team);
            }
        }
        
        return teams;
    }
    
    /**
     * Retrieves all tournaments from the database
     * @return List of tournament data as Object arrays
     * @throws SQLException if query execution fails
     */
    public static List<Object[]> getAllTournaments() throws SQLException {
        List<Object[]> tournaments = new ArrayList<>();
        String query = "SELECT TournamentID, Name, Location, StartDate, EndDate FROM TOURNAMENTS";
        
        try (ResultSet rs = executeQuery(query)) {
            while (rs.next()) {
                Object[] tournament = new Object[5];
                tournament[0] = rs.getInt("TournamentID");
                tournament[1] = rs.getString("Name");
                tournament[2] = rs.getString("Location");
                tournament[3] = rs.getDate("StartDate");
                tournament[4] = rs.getDate("EndDate");
                tournaments.add(tournament);
            }
        }
        
        return tournaments;
    }
    
    /**
     * Retrieves all matches from the database
     * @return List of match data as Object arrays
     * @throws SQLException if query execution fails
     */
    public static List<Object[]> getAllMatches() throws SQLException {
        List<Object[]> matches = new ArrayList<>();
        String query = "SELECT m.MatchID, m.Date, m.Score, m.Result, " +
                       "t1.Name as Team1, t2.Name as Team2, tour.Name as Tournament " +
                       "FROM MATCHES m " +
                       "JOIN TEAM t1 ON m.Team1ID = t1.TeamID " +
                       "JOIN TEAM t2 ON m.Team2ID = t2.TeamID " +
                       "JOIN TOURNAMENTS tour ON m.TournamentID = tour.TournamentID";
        
        try (ResultSet rs = executeQuery(query)) {
            while (rs.next()) {
                Object[] match = new Object[7];
                match[0] = rs.getInt("MatchID");
                match[1] = rs.getDate("Date");
                match[2] = rs.getString("Score");
                match[3] = rs.getString("Result");
                match[4] = rs.getString("Team1");
                match[5] = rs.getString("Team2");
                match[6] = rs.getString("Tournament");
                matches.add(match);
            }
        }
        
        return matches;
    }
    
    /**
     * Retrieves player performance data
     * @param playerId ID of the player
     * @return Player performance data as an Object array
     * @throws SQLException if query execution fails
     */
    public static Object[] getPlayerPerformance(int playerId) throws SQLException {
        String query = "SELECT * FROM PERFORMANCES WHERE PlayerID = ?";
        
        try (ResultSet rs = executeQuery(query, playerId)) {
            if (rs.next()) {
                Object[] performance = new Object[9];
                performance[0] = rs.getInt("Matches");
                performance[1] = rs.getInt("Innings");
                performance[2] = rs.getInt("Runs");
                performance[3] = rs.getInt("Wickets");
                performance[4] = rs.getDouble("BattingAverage");
                performance[5] = rs.getDouble("BowlingAverage");
                performance[6] = rs.getDouble("EconomyRate");
                performance[7] = rs.getDouble("BattingStrikeRate");
                performance[8] = rs.getDouble("BowlingStrikeRate");
                return performance;
            }
        }
        
        return null;
    }
    
    /**
     * Calls a stored procedure to add a new player
     * @param name Player name
     * @param age Player age
     * @param role Player role
     * @param ranking Player ranking
     * @param teamId Team ID
     * @return Player ID of the newly added player
     * @throws SQLException if procedure execution fails
     */
    public static int addNewPlayer(String name, int age, String role, int ranking, int teamId) throws SQLException {
        Connection conn = getConnection();
        String sql = "{CALL INSERT_NEW_PLAYER(?, ?, ?, ?, ?, ?)}";
        
        try (java.sql.CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, name);
            cstmt.setInt(2, age);
            cstmt.setString(3, role);
            cstmt.setInt(4, ranking);
            cstmt.setInt(5, teamId);
            cstmt.registerOutParameter(6, java.sql.Types.INTEGER);
            
            cstmt.execute();
            return cstmt.getInt(6);
        }
    }
    
    /**
     * Calls a stored procedure to update player performance
     * @param playerId Player ID
     * @param matches Number of matches
     * @param innings Number of innings
     * @param runs Total runs
     * @param wickets Total wickets
     * @return true if update was successful
     * @throws SQLException if procedure execution fails
     */
    public static boolean updatePlayerPerformance(int playerId, int matches, int innings, int runs, int wickets) throws SQLException {
        Connection conn = getConnection();
        String sql = "{CALL UPDATE_PLAYER_PERFORMANCE(?, ?, ?, ?, ?)}";
        
        try (java.sql.CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setInt(1, playerId);
            cstmt.setInt(2, matches);
            cstmt.setInt(3, innings);
            cstmt.setInt(4, runs);
            cstmt.setInt(5, wickets);
            
            cstmt.execute();
            return true;
        }
    }
}