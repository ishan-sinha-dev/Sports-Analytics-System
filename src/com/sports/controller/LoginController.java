package com.sports.controller;

import com.sports.dao.UserDAO;
import com.sports.dao.CoachDAO;
import com.sports.dao.TeamDAO;
import com.sports.dao.AnalystDAO;
import com.sports.model.Coach;
import com.sports.model.Team;
import com.sports.model.Analyst;
import com.sports.model.User;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import javafx.collections.ObservableList;
import java.util.List;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Button loginButton;
    @FXML
    private Button signupButton;
    @FXML
    private Button registerButton;
    @FXML
    private Hyperlink toggleLink;
    @FXML
    private ComboBox<String> roleComboBox; // Updated to ComboBox
    @FXML
    private TextField coachExperienceField;
    @FXML
    private ComboBox<Team> coachTeamComboBox;
    @FXML
    private TextField analystExpertiseField;

    private final UserDAO userDAO = new UserDAO();
    private boolean isLoginView = true;

    @FXML
    private void handleSignupClick() {
        toggleView();
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Validation Error", "Email and Password are required", Alert.AlertType.WARNING);
            return;
        }

        try {
            User user = userDAO.getUserByEmail(email);
            if (user != null && user.getPassword().equals(password)) {
                showAlert("Login Successful", "Welcome " + user.getFirstName() + "!", Alert.AlertType.INFORMATION);
                switchToMainView();
            } else {
                showAlert("Login Failed", "Invalid email or password", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Unable to connect to database: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void toggleView() {
        isLoginView = !isLoginView;

        // Toggle visibility of fields
        firstNameField.setVisible(!isLoginView);
        lastNameField.setVisible(!isLoginView);
        confirmPasswordField.setVisible(!isLoginView);
        roleComboBox.setVisible(!isLoginView);
        coachExperienceField.setVisible(false); // Ensure coach fields are hidden
        coachTeamComboBox.setVisible(false); // Ensure coach fields are hidden
        analystExpertiseField.setVisible(false); // Ensure analyst fields are hidden

        // Toggle visibility of buttons
        loginButton.setVisible(isLoginView);
        signupButton.setVisible(isLoginView);
        registerButton.setVisible(!isLoginView);

        // Update link text
        toggleLink.setText(isLoginView ? "Don't have an account? Sign up" : "Already have an account? Login");

        // Clear fields
        clearFields();
    }

    @FXML
    private void handleRegister() {
        String firstName = firstNameField.getText();
        String lastName = lastNameField.getText();
        String email = emailField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String role = roleComboBox.getValue(); // Updated to get value from ComboBox

        // Validate fields
        if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty() || password.isEmpty()
                || confirmPassword.isEmpty() || role == null) {
            showAlert("Validation Error", "All fields are required", Alert.AlertType.WARNING);
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Validation Error", "Passwords do not match", Alert.AlertType.WARNING);
            return;
        }

        try {
            // Check if user already exists
            if (userDAO.getUserByEmail(email) != null) {
                showAlert("Registration Error", "Email already exists", Alert.AlertType.ERROR);
                return;
            }

            // Create new user
            User newUser = new User();
            newUser.setFirstName(firstName);
            newUser.setLastName(lastName);
            newUser.setEmailID(email);
            newUser.setPassword(password);
            newUser.setRole(role); // Set the role

            if (userDAO.insertUser(newUser)) {
                // Retrieve the UserID of the newly inserted user
                User insertedUser = userDAO.getUserByEmail(email);
                if (insertedUser == null) {
                    showAlert("Registration Error", "Failed to retrieve user ID", Alert.AlertType.ERROR);
                    return;
                }

                int userID = insertedUser.getUserID();

                if ("Coach".equals(role)) {
                    String experience = coachExperienceField.getText();
                    Team selectedTeam = coachTeamComboBox.getValue();

                    if (experience.isEmpty() || selectedTeam == null) {
                        showAlert("Validation Error", "Coach experience and team are required",
                                Alert.AlertType.WARNING);
                        return;
                    }

                    try {
                        CoachDAO coachDAO = new CoachDAO();
                        Coach coach = new Coach();
                        coach.setUserID(userID);
                        coach.setExperience(Integer.parseInt(experience));
                        coach.setTeamAssigned(selectedTeam.getTeamID());
                        coachDAO.insertCoach(coach);
                    } catch (SQLException e) {
                        showAlert("Database Error", "Error saving coach data: " + e.getMessage(),
                                Alert.AlertType.ERROR);
                        return;
                    }
                } else if ("Analyst".equals(role)) {
                    String expertise = analystExpertiseField.getText();

                    if (expertise.isEmpty()) {
                        showAlert("Validation Error", "Analyst expertise is required", Alert.AlertType.WARNING);
                        return;
                    }

                    try {
                        AnalystDAO analystDAO = new AnalystDAO();
                        Analyst analyst = new Analyst();
                        analyst.setUserID(userID);
                        analyst.setAreaOfExpertise(expertise);
                        analystDAO.insertAnalyst(analyst);
                    } catch (SQLException e) {
                        showAlert("Database Error", "Error saving analyst data: " + e.getMessage(),
                                Alert.AlertType.ERROR);
                        return;
                    }
                }

                showAlert("Registration Successful", "Please login with your credentials", Alert.AlertType.INFORMATION);
                toggleView(); // Switch back to login view
            } else {
                showAlert("Registration Error", "Failed to create account", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            showAlert("Database Error", "Error creating account: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void initialize() {
        // ...existing code...
        roleComboBox.getItems().clear(); // Clear existing items to avoid duplicates
        roleComboBox.getItems().addAll("Coach", "Analyst");
        roleComboBox.setOnAction(event -> handleRoleSelection());
        loadAvailableTeams(); // Load teams when initializing
        // ...existing code...
    }

    private void handleRoleSelection() {
        String selectedRole = roleComboBox.getValue();
        boolean isCoach = "Coach".equals(selectedRole);
        boolean isAnalyst = "Analyst".equals(selectedRole);

        coachExperienceField.setVisible(isCoach);
        coachTeamComboBox.setVisible(isCoach);
        analystExpertiseField.setVisible(isAnalyst);
    }

    private void loadAvailableTeams() {
        try {
            TeamDAO teamDAO = new TeamDAO();
            List<Team> teams = teamDAO.getAllTeams();
            ObservableList<Team> teamList = FXCollections.observableArrayList(teams);
            coachTeamComboBox.setItems(teamList);
        } catch (SQLException e) {
            showAlert("Database Error", "Error loading teams: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }

    private void switchToMainView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sports/view/MainView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            showAlert("Error", "Failed to load main view: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
