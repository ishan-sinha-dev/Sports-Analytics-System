package com.sports.controller;

import com.sports.dao.AchievementDAO;
import com.sports.model.Achievement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AchievementController {

    @FXML
    private TableView<Achievement> achievementTable;
    @FXML
    private TableColumn<Achievement, Integer> playerIDColumn;
    @FXML
    private TableColumn<Achievement, Integer> teamIDColumn;
    @FXML
    private TableColumn<Achievement, Date> dateColumn;
    @FXML
    private TableColumn<Achievement, String> descriptionColumn;
    @FXML
    private TableColumn<Achievement, Integer> noOfAchievementsColumn;

    @FXML
    private TextField playerIDField, teamIDField, descriptionField, noOfAchievementsField;
    @FXML
    private DatePicker datePicker;
    @FXML
    private TextField searchPlayerIDField;

    private final ObservableList<Achievement> achievementList = FXCollections.observableArrayList();
    private final AchievementDAO achievementDAO = new AchievementDAO();

    @FXML
    public void initialize() {
        playerIDColumn.setCellValueFactory(new PropertyValueFactory<>("playerID"));
        teamIDColumn.setCellValueFactory(new PropertyValueFactory<>("teamID"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        noOfAchievementsColumn.setCellValueFactory(new PropertyValueFactory<>("noOfAchievements"));

        loadAchievements();

        achievementTable.setOnMouseClicked(event -> {
            Achievement selected = achievementTable.getSelectionModel().getSelectedItem();
            if (selected != null)
                fillForm(selected);
        });
    }

    private void fillForm(Achievement a) {
        playerIDField.setText(String.valueOf(a.getPlayerID()));
        teamIDField.setText(String.valueOf(a.getTeamID()));
        descriptionField.setText(a.getDescription());
        noOfAchievementsField.setText(String.valueOf(a.getNoOfAchievements()));
        datePicker.setValue(a.getDate().toLocalDate());
    }

    @FXML
    private void handleAddAchievement() {
        try {
            Achievement achievement = new Achievement();
            achievement.setPlayerID(Integer.parseInt(playerIDField.getText()));
            achievement.setTeamID(Integer.parseInt(teamIDField.getText()));
            achievement.setDate(Date.valueOf(datePicker.getValue()));
            achievement.setDescription(descriptionField.getText());
            achievement.setNoOfAchievements(Integer.parseInt(noOfAchievementsField.getText()));

            if (achievementDAO.insertAchievement(achievement)) {
                showAlert("Success", "Achievement added successfully", Alert.AlertType.INFORMATION);
                loadAchievements();
                clearFields();
            } else {
                showAlert("Error", "Failed to add achievement", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleUpdateAchievement() {
        try {
            Achievement achievement = new Achievement();
            achievement.setPlayerID(Integer.parseInt(playerIDField.getText()));
            achievement.setTeamID(Integer.parseInt(teamIDField.getText()));
            achievement.setDate(Date.valueOf(datePicker.getValue()));
            achievement.setDescription(descriptionField.getText());
            achievement.setNoOfAchievements(Integer.parseInt(noOfAchievementsField.getText()));

            if (achievementDAO.updateAchievement(achievement)) {
                showAlert("Success", "Achievement updated successfully", Alert.AlertType.INFORMATION);
                loadAchievements();
                clearFields();
            } else {
                showAlert("Error", "Failed to update achievement", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleDeleteAchievement() {
        try {
            int playerID = Integer.parseInt(playerIDField.getText());
            if (achievementDAO.deleteAchievementsByPlayer(playerID)) {
                showAlert("Success", "Achievement deleted successfully", Alert.AlertType.INFORMATION);
                loadAchievements();
                clearFields();
            } else {
                showAlert("Error", "Failed to delete achievement", Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid player ID", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleClearFields() {
        clearFields();
    }

    private void clearFields() {
        playerIDField.clear();
        teamIDField.clear();
        descriptionField.clear();
        noOfAchievementsField.clear();
        datePicker.setValue(LocalDate.now());
    }

    @FXML
    public void loadAchievements() {
        try {
            achievementList.clear();
            List<Achievement> achievements = achievementDAO.getAllAchievements();
            achievementList.addAll(achievements);
            achievementTable.setItems(achievementList);
        } catch (SQLException e) {
            showAlert("Error", "Failed to load achievements: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleSearchAchievement() {
        try {
            int playerID = Integer.parseInt(searchPlayerIDField.getText());
            List<Achievement> results = achievementDAO.getAchievementsByPlayer(playerID);
            achievementList.setAll(results);
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid Player ID format", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showAlert("Error", "Database error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void applyDarkTheme(Scene scene) {
        scene.getStylesheets().add(getClass().getResource("/com/sports/view/dark-theme.css").toExternalForm());
    }
}
