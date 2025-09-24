package com.sports.dao;

import com.sports.model.User;
import com.sports.connector.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class UserDAO {
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String query = "SELECT * FROM USER";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query);
                ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setUserID(rs.getInt("UserID"));
                user.setFirstName(rs.getString("FirstName"));
                user.setLastName(rs.getString("LastName"));
                user.setEmailID(rs.getString("EmailID"));
                user.setPassword(rs.getString("Password"));
                users.add(user);
            }
        }
        return users;
    }

    public User getUserByEmail(String email) throws SQLException {
        String query = "SELECT * FROM USER WHERE EmailID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserID(rs.getInt("UserID"));
                    user.setFirstName(rs.getString("FirstName"));
                    user.setLastName(rs.getString("LastName"));
                    user.setEmailID(rs.getString("EmailID"));
                    user.setPassword(rs.getString("Password"));
                    return user;
                }
            }
        }
        return null;
    }

    public boolean insertUser(User user) throws SQLException {
        String query = "INSERT INTO USER (FirstName, LastName, EmailID, Password, Role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getLastName());
            stmt.setString(3, user.getEmailID());
            stmt.setString(4, user.getPassword());
            stmt.setString(5, user.getRole()); // Added role parameter
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateUser(User user) throws SQLException {
        String query = "UPDATE USER SET FirstName = ?, LastName = ?, EmailID = ?, Password = ? WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getLastName());
            stmt.setString(3, user.getEmailID());
            stmt.setString(4, user.getPassword());
            stmt.setInt(5, user.getUserID());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteUser(int userID) throws SQLException {
        String query = "DELETE FROM USER WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, userID);
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteUserByEmail(String email) throws SQLException {
        String query = "DELETE FROM USER WHERE EmailID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, email);
            return stmt.executeUpdate() > 0;
        }
    }
}