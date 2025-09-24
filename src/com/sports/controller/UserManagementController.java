package com.sports.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

import com.sports.model.User;
import com.sports.connector.DatabaseConnection;

public class UserManagementController {

    @FXML
    private TableView<User> userTable;
    @FXML
    private TableColumn<User, Integer> idColumn;
    @FXML
    private TableColumn<User, String> usernameColumn;
    @FXML
    private TableColumn<User, String> nameColumn;
    @FXML
    private TableColumn<User, String> emailColumn;
    @FXML
    private TableColumn<User, String> roleColumn;

    @FXML
    private TextField idField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField nameField;
    @FXML
    private TextField emailField;
    @FXML
    private ComboBox<String> roleComboBox;

    private ObservableList<User> userList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("userID"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        nameColumn.setCellValueFactory(cellData -> {
            User user = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(user.getFirstName() + " " + user.getLastName());
        });
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("emailID"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));

        roleComboBox.setItems(FXCollections.observableArrayList("Coach", "Analyst"));

        loadUsers();

        userTable.setOnMouseClicked(event -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                fillForm(selected);
            }
        });
    }

    private void fillForm(User user) {
        idField.setText(String.valueOf(user.getUserID()));
        usernameField.setText(user.getFirstName());
        nameField.setText(user.getLastName());
        emailField.setText(user.getEmailID());
        roleComboBox.setValue(user.getRole());
    }

    @FXML
    private void handleAddUser(ActionEvent event) {
        String firstName = usernameField.getText();
        String lastName = nameField.getText();
        String emailID = emailField.getText();
        String role = roleComboBox.getValue();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO users (first_name, last_name, email_id, password, role) VALUES (?, ?, ?, ?, ?)")) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, emailID);
            stmt.setString(4, "default123");
            stmt.setString(5, role);
            stmt.executeUpdate();

            loadUsers();
            clearFields();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleUpdateUser(ActionEvent event) {
        int userID = Integer.parseInt(idField.getText());
        String firstName = usernameField.getText();
        String lastName = nameField.getText();
        String emailID = emailField.getText();
        String role = roleComboBox.getValue();

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE users SET first_name=?, last_name=?, email_id=?, role=? WHERE user_id=?")) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, emailID);
            stmt.setString(4, role);
            stmt.setInt(5, userID);
            stmt.executeUpdate();

            loadUsers();
            clearFields();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleDeleteUser(ActionEvent event) {
        int userID = Integer.parseInt(idField.getText());

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Check the user's role
            String roleQuery = "SELECT role FROM users WHERE user_id = ?";
            try (PreparedStatement roleStmt = conn.prepareStatement(roleQuery)) {
                roleStmt.setInt(1, userID);
                ResultSet rs = roleStmt.executeQuery();

                if (rs.next()) {
                    String role = rs.getString("role");

                    // Delete from the respective table based on role
                    if ("Coach".equalsIgnoreCase(role)) {
                        try (PreparedStatement deleteCoachStmt = conn
                                .prepareStatement("DELETE FROM coaches WHERE user_id = ?")) {
                            deleteCoachStmt.setInt(1, userID);
                            deleteCoachStmt.executeUpdate();
                        }
                    } else if ("Analyst".equalsIgnoreCase(role)) {
                        try (PreparedStatement deleteAnalystStmt = conn
                                .prepareStatement("DELETE FROM analysts WHERE user_id = ?")) {
                            deleteAnalystStmt.setInt(1, userID);
                            deleteAnalystStmt.executeUpdate();
                        }
                    }
                }
            }

            // Delete from the users table
            try (PreparedStatement deleteUserStmt = conn.prepareStatement("DELETE FROM users WHERE user_id = ?")) {
                deleteUserStmt.setInt(1, userID);
                deleteUserStmt.executeUpdate();
            }

            loadUsers();
            clearFields();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleClearFields() {
        clearFields();
    }

    private void clearFields() {
        idField.clear();
        usernameField.clear();
        nameField.clear();
        emailField.clear();
        roleComboBox.setValue(null);
    }

    private void loadUsers() {
        userList.clear();
        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {

            while (rs.next()) {
                userList.add(new User(
                        rs.getInt("userID"),
                        rs.getString("firstName"),
                        rs.getString("lastName"),
                        rs.getString("emailID"),
                        rs.getString("password"),
                        rs.getString("role")));
            }

            userTable.setItems(userList);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
