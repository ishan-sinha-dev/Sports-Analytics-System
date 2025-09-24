package com.sports.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.event.ActionEvent;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;

import com.sports.dao.MatchDAO;
import com.sports.model.Match;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;
import javafx.scene.Scene;

public class MatchController {

    @FXML
    private TableView<Match> matchTable;
    @FXML
    private TableColumn<Match, Integer> matchIDColumn;
    @FXML
    private TableColumn<Match, Date> dateColumn;
    @FXML
    private TableColumn<Match, String> scoreColumn;
    @FXML
    private TableColumn<Match, String> resultColumn;
    @FXML
    private TableColumn<Match, Integer> team1IDColumn;
    @FXML
    private TableColumn<Match, Integer> team2IDColumn;
    @FXML
    private TableColumn<Match, Integer> tournamentIDColumn;

    @FXML
    private TextField matchIDField;
    @FXML
    private TextField dateField;
    @FXML
    private TextField scoreField;
    @FXML
    private TextField resultField;
    @FXML
    private TextField team1IDField;
    @FXML
    private TextField team2IDField;
    @FXML
    private TextField tournamentIDField;

    @FXML
    private Button addButton;
    @FXML
    private Button updateButton;
    @FXML
    private Button deleteButton;

    @FXML
    private TextField searchField;

    private MatchDAO matchDAO;
    private ObservableList<Match> matchList;

    public MatchController() {
        matchDAO = new MatchDAO();
    }

    @FXML
    private void initialize() {
        // Initialize columns
        matchIDColumn.setCellValueFactory(cellData -> cellData.getValue().matchIDProperty().asObject());
        dateColumn.setCellValueFactory(cellData -> cellData.getValue().dateProperty());
        scoreColumn.setCellValueFactory(cellData -> cellData.getValue().scoreProperty());
        resultColumn.setCellValueFactory(cellData -> cellData.getValue().resultProperty());
        team1IDColumn.setCellValueFactory(cellData -> cellData.getValue().team1IDProperty().asObject());
        team2IDColumn.setCellValueFactory(cellData -> cellData.getValue().team2IDProperty().asObject());
        tournamentIDColumn.setCellValueFactory(cellData -> cellData.getValue().tournamentIDProperty().asObject());

        // Load matches into the table
        loadMatches();

        // Set up table selection listener
        matchTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateFields(newSelection);
            }
        });

        Scene scene = matchTable.getScene();
        if (scene != null) {
            scene.getStylesheets().add(getClass().getResource("/com/sports/view/dark-theme.css").toExternalForm());
        }
    }

    private void loadMatches() {
        try {
            List<Match> matches = matchDAO.getAllMatches();
            matchList = FXCollections.observableArrayList(matches);
            matchTable.setItems(matchList);
        } catch (SQLException e) {
            showError("Database Error", "Error loading matches: " + e.getMessage());
        }
    }

    private void populateFields(Match match) {
        matchIDField.setText(String.valueOf(match.getMatchID()));
        dateField.setText(String.valueOf(match.getDate()));
        scoreField.setText(match.getScore());
        resultField.setText(match.getResult());
        team1IDField.setText(String.valueOf(match.getTeam1ID()));
        team2IDField.setText(String.valueOf(match.getTeam2ID()));
        tournamentIDField.setText(String.valueOf(match.getTournamentID()));
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        if (!validateInputs()) {
            return;
        }

        try {
            Match newMatch = new Match();
            newMatch.setMatchID(Integer.parseInt(matchIDField.getText()));
            newMatch.setDate(Date.valueOf(dateField.getText()));
            newMatch.setScore(scoreField.getText());
            newMatch.setResult(resultField.getText());
            newMatch.setTeam1ID(Integer.parseInt(team1IDField.getText()));
            newMatch.setTeam2ID(Integer.parseInt(team2IDField.getText()));
            newMatch.setTournamentID(Integer.parseInt(tournamentIDField.getText()));

            boolean success = matchDAO.insertMatch(newMatch);
            if (success) {
                matchList.add(newMatch);
                clearFields();
                showAlert("Success", "Match added successfully.");
            } else {
                showError("Add Failed", "Could not add match.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error adding match: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        Match selectedMatch = matchTable.getSelectionModel().getSelectedItem();

        if (selectedMatch == null) {
            showAlert("No Selection", "Please select a match to update.");
            return;
        }

        if (!validateInputs()) {
            return;
        }

        try {
            selectedMatch.setDate(Date.valueOf(dateField.getText()));
            selectedMatch.setScore(scoreField.getText());
            selectedMatch.setResult(resultField.getText());
            selectedMatch.setTeam1ID(Integer.parseInt(team1IDField.getText()));
            selectedMatch.setTeam2ID(Integer.parseInt(team2IDField.getText()));
            selectedMatch.setTournamentID(Integer.parseInt(tournamentIDField.getText()));

            boolean success = matchDAO.updateMatch(selectedMatch);
            if (success) {
                matchTable.refresh();
                clearFields();
                showAlert("Success", "Match updated successfully.");
            } else {
                showError("Update Failed", "Could not update match.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error updating match: " + e.getMessage());
        }
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        Match selectedMatch = matchTable.getSelectionModel().getSelectedItem();

        if (selectedMatch == null) {
            showAlert("No Selection", "Please select a match to delete.");
            return;
        }

        try {
            boolean success = matchDAO.deleteMatch(selectedMatch.getMatchID());
            if (success) {
                matchList.remove(selectedMatch);
                clearFields();
                showAlert("Success", "Match deleted successfully.");
            } else {
                showError("Delete Failed", "Could not delete match.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error deleting match: " + e.getMessage());
        }
    }

    @FXML
    private void handleClear(ActionEvent event) {
        clearFields();
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        String searchText = searchField.getText().toLowerCase().trim();

        if (searchText.isEmpty()) {
            matchTable.setItems(matchList);
            return;
        }

        ObservableList<Match> filteredList = FXCollections.observableArrayList();
        for (Match match : matchList) {
            // Search in relevant fields
            if (String.valueOf(match.getMatchID()).contains(searchText) ||
                    String.valueOf(match.getDate()).toLowerCase().contains(searchText) ||
                    match.getScore().toLowerCase().contains(searchText) ||
                    match.getResult().toLowerCase().contains(searchText) ||
                    String.valueOf(match.getTeam1ID()).contains(searchText) ||
                    String.valueOf(match.getTeam2ID()).contains(searchText) ||
                    String.valueOf(match.getTournamentID()).contains(searchText)) {
                filteredList.add(match);
            }
        }

        matchTable.setItems(filteredList);
    }

    @FXML
    private void handleRecordResult(ActionEvent event) {
        Match selectedMatch = matchTable.getSelectionModel().getSelectedItem();

        if (selectedMatch == null) {
            showAlert("No Selection", "Please select a match to record result.");
            return;
        }

        try {
            // Update the match result
            selectedMatch.setScore(scoreField.getText());
            selectedMatch.setResult(resultField.getText());

            boolean success = matchDAO.updateMatch(selectedMatch);
            if (success) {
                matchTable.refresh();
                clearFields();
                showAlert("Success", "Match result recorded successfully.");
            } else {
                showError("Update Failed", "Could not record match result.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error recording match result: " + e.getMessage());
        }
    }

    @FXML
    private void handleViewPerformance(ActionEvent event) {
        Match selectedMatch = matchTable.getSelectionModel().getSelectedItem();

        if (selectedMatch == null) {
            showAlert("No Selection", "Please select a match to view performance.");
            return;
        }

        try {
            // Here you would typically open a new window/dialog to show detailed
            // performance statistics
            // For now, we'll just show a basic alert with the match details
            StringBuilder performanceDetails = new StringBuilder();
            performanceDetails.append("Match ID: ").append(selectedMatch.getMatchID()).append("\n");
            performanceDetails.append("Date: ").append(selectedMatch.getDate()).append("\n");
            performanceDetails.append("Teams: ").append(selectedMatch.getTeam1ID()).append(" vs ")
                    .append(selectedMatch.getTeam2ID()).append("\n");
            performanceDetails.append("Score: ").append(selectedMatch.getScore()).append("\n");
            performanceDetails.append("Result: ").append(selectedMatch.getResult()).append("\n");

            showAlert("Match Performance", performanceDetails.toString());
        } catch (Exception e) {
            showError("Error", "Could not load match performance details: " + e.getMessage());
        }
    }

    private boolean validateInputs() {
        StringBuilder errorMessage = new StringBuilder();

        if (matchIDField.getText().isEmpty()) {
            errorMessage.append("Match ID is required.\n");
        } else {
            try {
                Integer.parseInt(matchIDField.getText());
            } catch (NumberFormatException e) {
                errorMessage.append("Match ID must be a number.\n");
            }
        }

        if (dateField.getText().isEmpty()) {
            errorMessage.append("Date is required.\n");
        }

        if (scoreField.getText().isEmpty()) {
            errorMessage.append("Score is required.\n");
        }

        if (resultField.getText().isEmpty()) {
            errorMessage.append("Result is required.\n");
        }

        if (team1IDField.getText().isEmpty()) {
            errorMessage.append("Team1 ID is required.\n");
        }

        if (team2IDField.getText().isEmpty()) {
            errorMessage.append("Team2 ID is required.\n");
        }

        if (tournamentIDField.getText().isEmpty()) {
            errorMessage.append("Tournament ID is required.\n");
        }

        if (errorMessage.length() > 0) {
            showError("Input Error", errorMessage.toString());
            return false;
        }

        return true;
    }

    private void clearFields() {
        matchIDField.clear();
        dateField.clear();
        scoreField.clear();
        resultField.clear();
        team1IDField.clear();
        team2IDField.clear();
        tournamentIDField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void applyDarkTheme(Scene scene) {
        scene.getStylesheets().add(getClass().getResource("/com/sports/view/dark-theme.css").toExternalForm());
    }
}
