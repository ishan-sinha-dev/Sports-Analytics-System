package com.sports.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for authentication and authorization in the Sports Analytics System.
 */
public class AuthenticationUtil {
    
    // Current logged-in user information
    private static int currentUserId = -1;
    private static String currentUserRole = null;
    private static String currentUserName = null;
    
    // Store user sessions
    private static final Map<String, Integer> activeSessions = new HashMap<>();
    
    /**
     * Authenticates a user with provided credentials
     * @param email User email
     * @param password User password
     * @return true if authentication is successful
     * @throws SQLException if database operation fails
     */
    public static boolean authenticate(String email, String password) throws SQLException {
        String query = "SELECT UserID, FirstName, LastName, Password FROM USER WHERE EmailID = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("Password");
                
                // In a real application, you would hash the input password and compare with stored hash
                // This is a simplified example - in production, use proper password hashing
                if (verifyPassword(password, storedPassword)) {
                    currentUserId = rs.getInt("UserID");
                    currentUserName = rs.getString("FirstName") + " " + rs.getString("LastName");
                    
                    // Determine user role
                    determineUserRole();
                    
                    // Generate and store session token
                    String sessionToken = generateSessionToken();
                    activeSessions.put(sessionToken, currentUserId);
                    
                    return true;
                }
            }
        }
        
        return false;
    }
    
    /**
     * Determines the role of the currently logged-in user
     * @throws SQLException if database operation fails
     */
    private static void determineUserRole() throws SQLException {
        // Check if user is an analyst
        String query = "SELECT UserID FROM ANALYST WHERE UserID = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                currentUserRole = "ANALYST";
                return;
            }
        }
        
        // Check if user is a coach
        query = "SELECT UserID FROM COACH WHERE UserID = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                currentUserRole = "COACH";
                return;
            }
        }
        
        // Check if user is an admin
        query = "SELECT UserID FROM ADMIN WHERE UserID = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            
            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                currentUserRole = "ADMIN";
                return;
            }
        }
        
        // Default role
        currentUserRole = "USER";
    }
    
    /**
     * Logs out the current user
     */
    public static void logout() {
        currentUserId = -1;
        currentUserRole = null;
        currentUserName = null;
    }
    
    /**
     * Checks if a user is currently logged in
     * @return true if a user is logged in
     */
    public static boolean isLoggedIn() {
        return currentUserId != -1;
    }
    
    /**
     * Gets the ID of the currently logged-in user
     * @return User ID or -1 if no user is logged in
     */
    public static int getCurrentUserId() {
        return currentUserId;
    }
    
    /**
     * Gets the role of the currently logged-in user
     * @return User role or null if no user is logged in
     */
    public static String getCurrentUserRole() {
        return currentUserRole;
    }
    
    /**
     * Gets the name of the currently logged-in user
     * @return User name or null if no user is logged in
     */
    public static String getCurrentUserName() {
        return currentUserName;
    }
    
    /**
     * Checks if the current user has permission for a specific action
     * @param requiredRole Role required for the action
     * @return true if the user has permission
     */
    public static boolean hasPermission(String requiredRole) {
        if (!isLoggedIn()) {
            return false;
        }
        
        // Admin has all permissions
        if ("ADMIN".equals(currentUserRole)) {
            return true;
        }
        
        // Check specific role permissions
        switch (requiredRole) {
            case "ADMIN":
                return "ADMIN".equals(currentUserRole);
            case "ANALYST":
                return "ANALYST".equals(currentUserRole) || "ADMIN".equals(currentUserRole);
            case "COACH":
                return "COACH".equals(currentUserRole) || "ADMIN".equals(currentUserRole);
            case "USER":
                return true; // All logged-in users have basic user permissions
            default:
                return false;
        }
    }
    
    /**
     * Verifies if the provided password matches the stored password
     * @param inputPassword Password provided by the user
     * @param storedPassword Password stored in the database
     * @return true if the passwords match
     */
    private static boolean verifyPassword(String inputPassword, String storedPassword) {
        try {
            // Split the stored password into salt and hash
            String[] parts = storedPassword.split(":");
            if (parts.length != 2) {
                return false;
            }
            
            String salt = parts[0];
            String storedHash = parts[1];
            
            // Hash the input password with the same salt
            String inputHash = hashPassword(inputPassword, salt);
            
            // Compare the hashes
            return storedHash.equals(inputHash);
        } catch (NoSuchAlgorithmException e) {
            System.err.println("Password verification failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Hashes a password with the provided salt
     * @param password Password to hash
     * @param salt Salt to use for hashing
     * @return Hashed password
     * @throws NoSuchAlgorithmException if the hashing algorithm is not available
     */
    private static String hashPassword(String password, String salt) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt.getBytes());
        byte[] hashedPassword = md.digest(password.getBytes());
        return Base64.getEncoder().encodeToString(hashedPassword);
    }
    
    /**
     * Generates a new password hash with a random salt
     * @param password Password to hash
     * @return Salt and hash combined with a colon separator
     * @throws NoSuchAlgorithmException if the hashing algorithm is not available
     */
    public static String generatePasswordHash(String password) throws NoSuchAlgorithmException {
        // Generate a random salt
        SecureRandom random = new SecureRandom();
        byte[] saltBytes = new byte[16];
        random.nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        
        // Hash the password with the salt
        String hash = hashPassword(password, salt);
        
        // Return the salt and hash combined
        return salt + ":" + hash;
    }
    
    /**
     * Generates a new session token
     * @return Generated session token
     */
    private static String generateSessionToken() {
        try {
            SecureRandom random = new SecureRandom();
            byte[] tokenBytes = new byte[32];
            random.nextBytes(tokenBytes);
            return Base64.getEncoder().encodeToString(tokenBytes);
        } catch (Exception e) {
            // Fallback to a simple token generation
            return System.currentTimeMillis() + "-" + Math.random();
        }
    }
    
    /**
     * Validates a session token and returns the associated user ID
     * @param token Session token to validate
     * @return User ID associated with the token or -1 if invalid
     */
    public static int validateSessionToken(String token) {
        if (token == null || token.isEmpty()) {
            return -1;
        }
        
        Integer userId = activeSessions.get(token);
        return userId != null ? userId : -1;
    }
    
    /**
     * Invalidates a session token
     * @param token Session token to invalidate
     */
    public static void invalidateSessionToken(String token) {
        if (token != null) {
            activeSessions.remove(token);
        }
    }
    
    /**
     * Registers a new user in the system
     * @param firstName User's first name
     * @param lastName User's last name
     * @param email User's email
     * @param password User's password
     * @return true if registration is successful
     * @throws SQLException if database operation fails
     * @throws NoSuchAlgorithmException if password hashing fails
     */
    public static boolean registerUser(String firstName, String lastName, String email, String password) 
            throws SQLException, NoSuchAlgorithmException {
        
        // Check if email already exists
        String checkQuery = "SELECT COUNT(*) FROM USER WHERE EmailID = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(checkQuery)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) > 0) {
                return false; // Email already exists
            }
        }
        
        // Hash the password
        String hashedPassword = generatePasswordHash(password);
        
        // Insert the new user
        String insertQuery = "INSERT INTO USER (FirstName, LastName, EmailID, Password) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
            
            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, email);
            stmt.setString(4, hashedPassword);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
}