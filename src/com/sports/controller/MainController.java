package com.sports.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.application.Platform;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class MainController implements Initializable {

    @FXML
    private TabPane mainTabPane;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize main controller
    }

    @FXML
    private void handleExit(ActionEvent event) {
        Platform.exit();
    }

    @FXML
    private void showPlayers(ActionEvent event) {
        loadTabContent("Players", "/com/sports/view/PlayerView.fxml");
    }

    @FXML
    private void showTeams(ActionEvent event) {
        loadTabContent("Teams", "/com/sports/view/teams.fxml");
    }

    @FXML
    private void showTournaments(ActionEvent event) {
        loadTabContent("Tournaments", "/com/sports/view/tournaments.fxml");
    }

    @FXML
    private void showMatches(ActionEvent event) {
        loadTabContent("Matches", "/com/sports/view/matches.fxml");
    }

    @FXML
    private void showPerformances(ActionEvent event) {
        loadTabContent("Performances", "/com/sports/view/performances.fxml");
    }

    @FXML
    private void showAnalysts(ActionEvent event) {
        loadTabContent("Analysts", "/com/sports/view/analyst.fxml");
    }

    @FXML
    private void showAchievements() {
        loadTabContent("Achievements", "/com/sports/view/achievements.fxml");
    }

    @FXML
    private void showAbout(ActionEvent event) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("About Sports Analytics System");
        alert.setHeaderText("Sports Analytics System v1.0");
        alert.setContentText("A database application for managing sports data and analytics.\n\n" +
                "Created by: DBMS Project Team\n" +
                "Harsh Mate, Ishan Sinha, Jeel Patel, Jiya Tyagi");
        alert.showAndWait();
    }

    @FXML
    private void handleDeleteUser(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/sports/view/usermanagement.fxml"));
            Parent root = loader.load();

            UserManagementController controller = loader.getController();
            controller.handleDeleteUser(event);
        } catch (IOException e) {
            showError("Error", "Failed to load User Management view: " + e.getMessage());
        }
    }

    private void loadTabContent(String title, String fxmlPath) {
        try {
            // Check if tab already exists
            for (Tab tab : mainTabPane.getTabs()) {
                if (tab.getText().equals(title)) {
                    mainTabPane.getSelectionModel().select(tab);
                    return;
                }
            }

            // Load new tab content
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent content = loader.load();

            Tab tab = new Tab(title);
            tab.setContent(content);
            mainTabPane.getTabs().add(tab);
            mainTabPane.getSelectionModel().select(tab);

        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading view", e.getMessage());
        }
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}