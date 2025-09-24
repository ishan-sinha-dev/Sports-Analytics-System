package com.sports.controller;

import com.sports.dao.PerformanceDAO;
import com.sports.model.Performance;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert.AlertType;

import java.sql.*;
import java.util.List;

public class PerformanceController {

    @FXML private TableView<Performance> performanceTable;
    @FXML private TableColumn<Performance, Integer> playerIDColumn;
    @FXML private TableColumn<Performance, Integer> matchesColumn;
    @FXML private TableColumn<Performance, Integer> inningsColumn;
    @FXML private TableColumn<Performance, Integer> runsColumn;
    @FXML private TableColumn<Performance, Integer> wicketsColumn;
    @FXML private TableColumn<Performance, Double> battingAvgColumn;
    @FXML private TableColumn<Performance, Double> bowlingAvgColumn;
    @FXML private TableColumn<Performance, Double> economyColumn;
    @FXML private TableColumn<Performance, Double> battingSRColumn;
    @FXML private TableColumn<Performance, Double> bowlingSRColumn;

    @FXML private TextField playerIDField;
    @FXML private TextField matchesField;
    @FXML private TextField inningsField;
    @FXML private TextField runsField;
    @FXML private TextField wicketsField;
    @FXML private TextField battingAvgField;
    @FXML private TextField bowlingAvgField;
    @FXML private TextField economyField;
    @FXML private TextField battingSRField;
    @FXML private TextField bowlingSRField;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> filterComboBox;

    private PerformanceDAO performanceDAO;
    private ObservableList<Performance> performanceList;

    public PerformanceController() {
        performanceDAO = new PerformanceDAO();
    }

    @FXML
    public void initialize() {
        // Initialize the ObservableList
        performanceList = FXCollections.observableArrayList();
        performanceTable.setItems(performanceList);

        // Initialize table columns
        playerIDColumn.setCellValueFactory(new PropertyValueFactory<>("playerID"));
        matchesColumn.setCellValueFactory(new PropertyValueFactory<>("matches"));
        inningsColumn.setCellValueFactory(new PropertyValueFactory<>("innings"));
        runsColumn.setCellValueFactory(new PropertyValueFactory<>("runs"));
        wicketsColumn.setCellValueFactory(new PropertyValueFactory<>("wickets"));
        battingAvgColumn.setCellValueFactory(new PropertyValueFactory<>("battingAverage"));
        bowlingAvgColumn.setCellValueFactory(new PropertyValueFactory<>("bowlingAverage"));
        economyColumn.setCellValueFactory(new PropertyValueFactory<>("economyRate"));
        battingSRColumn.setCellValueFactory(new PropertyValueFactory<>("battingStrikeRate"));
        bowlingSRColumn.setCellValueFactory(new PropertyValueFactory<>("bowlingStrikeRate"));

        // Initialize filter options
        filterComboBox.setItems(FXCollections.observableArrayList(
            "All", "Player ID", "Matches", "Innings", "Runs", "Wickets"
        ));

        // Set up table selection listener
        performanceTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                fillForm(newSelection);
            }
        });

        // Load initial data
        try {
            List<Performance> performances = performanceDAO.getAllPerformances();
            performanceList.addAll(performances);
            clearFields();
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Failed to load performances: " + e.getMessage());
        }
    }

    private void fillForm(Performance p) {
        playerIDField.setText(String.valueOf(p.getPlayerID()));
        matchesField.setText(String.valueOf(p.getMatches()));
        inningsField.setText(String.valueOf(p.getInnings()));
        runsField.setText(String.valueOf(p.getRuns()));
        wicketsField.setText(String.valueOf(p.getWickets()));
        battingAvgField.setText(String.valueOf(p.getBattingAverage()));
        bowlingAvgField.setText(String.valueOf(p.getBowlingAverage()));
        economyField.setText(String.valueOf(p.getEconomyRate()));
        battingSRField.setText(String.valueOf(p.getBattingStrikeRate()));
        bowlingSRField.setText(String.valueOf(p.getBowlingStrikeRate()));
    }

    @FXML
    private void handleClear(ActionEvent event) {
        clearFields();
    }

    private void clearFields() {
        playerIDField.clear();
        matchesField.clear();
        inningsField.clear();
        runsField.clear();
        wicketsField.clear();
        battingAvgField.clear();
        bowlingAvgField.clear();
        economyField.clear();
        battingSRField.clear();
        bowlingSRField.clear();
    }

    @FXML
    private void handleSearch(ActionEvent event) {
        try {
            int playerID = Integer.parseInt(searchField.getText());
            List<Performance> performances = performanceDAO.getPerformanceByPlayer(playerID);
            performanceList = FXCollections.observableArrayList(performances);
            performanceTable.setItems(performanceList);
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Error searching performances: " + e.getMessage());
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Input Error", "Please enter a valid Player ID");
        }
    }

    @FXML
    private void handlePlayerHistory(ActionEvent event) {
        Performance selectedPerformance = performanceTable.getSelectionModel().getSelectedItem();
        if (selectedPerformance == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a performance to view history.");
            return;
        }
        
        try {
            List<Performance> history = performanceDAO.getPerformanceByPlayer(selectedPerformance.getPlayerID());
            performanceList = FXCollections.observableArrayList(history);
            performanceTable.setItems(performanceList);
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Error loading player history: " + e.getMessage());
        }
    }

    @FXML
    private void handleExportData(ActionEvent event) {
        // TODO: Implement export functionality
        showAlert(AlertType.INFORMATION, "Export", "Export functionality to be implemented.");
    }

    @FXML
    private void handleDelete(ActionEvent event) {
        Performance selectedPerformance = performanceTable.getSelectionModel().getSelectedItem();
        if (selectedPerformance == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a performance to delete.");
            return;
        }

        try {
            performanceDAO.deletePerformance(selectedPerformance.getPlayerID());
            performanceList.remove(selectedPerformance);
            clearFields();
            showAlert(AlertType.INFORMATION, "Success", "Performance deleted successfully.");
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Error deleting performance: " + e.getMessage());
        }
    }

    @FXML
    private void handleUpdate(ActionEvent event) {
        Performance selectedPerformance = performanceTable.getSelectionModel().getSelectedItem();
        if (selectedPerformance == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a performance to update.");
            return;
        }

        try {
            Performance updatedPerformance = new Performance();
            updatedPerformance.setPlayerID(Integer.parseInt(playerIDField.getText()));
            updatedPerformance.setMatches(Integer.parseInt(matchesField.getText()));
            updatedPerformance.setInnings(Integer.parseInt(inningsField.getText()));
            updatedPerformance.setRuns(Integer.parseInt(runsField.getText()));
            updatedPerformance.setWickets(Integer.parseInt(wicketsField.getText()));
            updatedPerformance.setBattingAverage(Double.parseDouble(battingAvgField.getText()));
            updatedPerformance.setBowlingAverage(Double.parseDouble(bowlingAvgField.getText()));
            updatedPerformance.setEconomyRate(Double.parseDouble(economyField.getText()));
            updatedPerformance.setBattingStrikeRate(Double.parseDouble(battingSRField.getText()));
            updatedPerformance.setBowlingStrikeRate(Double.parseDouble(bowlingSRField.getText()));

            performanceDAO.updatePerformance(updatedPerformance);
            
            // Update the table
            int index = performanceList.indexOf(selectedPerformance);
            performanceList.set(index, updatedPerformance);
            performanceTable.refresh();
            
            showAlert(AlertType.INFORMATION, "Success", "Performance updated successfully.");
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Input Error", "Please enter valid numeric values.");
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Error updating performance: " + e.getMessage());
        }
    }

    @FXML
    private void handleAdd(ActionEvent event) {
        try {
            Performance newPerformance = new Performance();
            newPerformance.setPlayerID(Integer.parseInt(playerIDField.getText()));
            newPerformance.setMatches(Integer.parseInt(matchesField.getText()));
            newPerformance.setInnings(Integer.parseInt(inningsField.getText()));
            newPerformance.setRuns(Integer.parseInt(runsField.getText()));
            newPerformance.setWickets(Integer.parseInt(wicketsField.getText()));
            newPerformance.setBattingAverage(Double.parseDouble(battingAvgField.getText()));
            newPerformance.setBowlingAverage(Double.parseDouble(bowlingAvgField.getText()));
            newPerformance.setEconomyRate(Double.parseDouble(economyField.getText()));
            newPerformance.setBattingStrikeRate(Double.parseDouble(battingSRField.getText()));
            newPerformance.setBowlingStrikeRate(Double.parseDouble(bowlingSRField.getText()));

            if (performanceDAO.insertPerformance(newPerformance)) {
                // Add to the table
                if (performanceList == null) {
                    performanceList = FXCollections.observableArrayList();
                }
                performanceList.add(newPerformance);
            performanceTable.setItems(performanceList);

                clearFields();
                showAlert(AlertType.INFORMATION, "Success", "Performance added successfully.");
            } else {
                showAlert(AlertType.ERROR, "Error", "Failed to add performance.");
            }
        } catch (NumberFormatException e) {
            showAlert(AlertType.ERROR, "Input Error", "Please enter valid numeric values.");
        } catch (SQLException e) {
            showAlert(AlertType.ERROR, "Database Error", "Error adding performance: " + e.getMessage());
        }
    }

    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
