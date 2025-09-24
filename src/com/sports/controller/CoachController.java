package com.sports.controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import com.sports.dao.CoachDAO;
import com.sports.dao.TeamDAO;
import com.sports.model.Coach;
import com.sports.model.Team;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class CoachController implements Initializable {
    
    @FXML private TableView<Coach> coachTable;
    @FXML private TableColumn<Coach, Integer> userIDColumn;
    @FXML private TableColumn<Coach, Integer> experienceColumn;
    @FXML private TableColumn<Coach, String> teamAssignedColumn;
    
    @FXML private TextField userIDField;
    @FXML private TextField experienceField;
    @FXML private ComboBox<Team> teamComboBox;
    @FXML private TextField searchField;
    
    private CoachDAO coachDAO;
    private TeamDAO teamDAO;
    private ObservableList<Coach> coachList;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize DAOs
        coachDAO = new CoachDAO();
        teamDAO = new TeamDAO();
        
        // Initialize columns
        userIDColumn.setCellValueFactory(new PropertyValueFactory<>("userID"));
        experienceColumn.setCellValueFactory(new PropertyValueFactory<>("experience"));
        teamAssignedColumn.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        
        // Load teams for team combo box
        loadTeams();
        
        // Load initial coach data
        loadCoaches();
        
        // Set up table selection listener
        coachTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateFields(newSelection);
            }
        });
    }
    
    private void loadTeams() {
        try {
            List<Team> teams = teamDAO.getAllTeams();
            teamComboBox.setItems(FXCollections.observableArrayList(teams));
        } catch (SQLException e) {
            showError("Database Error", "Error loading teams: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadCoaches() {
        try {
            List<Coach> coaches = coachDAO.getAllCoaches();
            coachList = FXCollections.observableArrayList(coaches);
            coachTable.setItems(coachList);
        } catch (SQLException e) {
            showError("Database Error", "Error loading coaches: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void populateFields(Coach coach) {
        userIDField.setText(String.valueOf(coach.getUserID()));
        experienceField.setText(String.valueOf(coach.getExperience()));
        
        // Find and select the correct team in the combo box
        for (Team team : teamComboBox.getItems()) {
            if (team.getTeamID() == coach.getTeamAssigned()) {
                teamComboBox.setValue(team);
                break;
            }
        }
    }
    
    @FXML
    private void handleClear(ActionEvent event) {
        clearFields();
        coachTable.getSelectionModel().clearSelection();
    }
    
    private void clearFields() {
        userIDField.clear();
        experienceField.clear();
        teamComboBox.getSelectionModel().clearSelection();
    }
    
    @FXML
    private void handleDelete(ActionEvent event) {
        Coach selectedCoach = coachTable.getSelectionModel().getSelectedItem();
        
        if (selectedCoach == null) {
            showAlert("No Selection", "Please select a coach to delete.");
            return;
        }
        
        try {
            boolean success = coachDAO.deleteCoach(selectedCoach.getUserID());
            
            if (success) {
                coachList.remove(selectedCoach);
                clearFields();
                showAlert("Success", "Coach deleted successfully.");
            } else {
                showError("Delete Failed", "Could not delete coach.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error deleting coach: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleUpdate(ActionEvent event) {
        Coach selectedCoach = coachTable.getSelectionModel().getSelectedItem();
        
        if (selectedCoach == null) {
            showAlert("No Selection", "Please select a coach to update.");
            return;
        }
        
        if (!validateInputs()) {
            return;
        }
        
        try {
            // Update coach object with form values
            selectedCoach.setExperience(Integer.parseInt(experienceField.getText()));
            selectedCoach.setTeamAssigned(teamComboBox.getValue().getTeamID());
            
            boolean success = coachDAO.updateCoach(selectedCoach);
            
            if (success) {
                // Refresh the table
                int index = coachList.indexOf(selectedCoach);
                coachList.set(index, selectedCoach);
                coachTable.refresh();
                
                showAlert("Success", "Coach updated successfully.");
            } else {
                showError("Update Failed", "Could not update coach.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error updating coach: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleAdd(ActionEvent event) {
        if (!validateInputs()) {
            return;
        }
        
        try {
            // Create new coach from form
            Coach newCoach = new Coach();
            newCoach.setUserID(Integer.parseInt(userIDField.getText()));
            newCoach.setExperience(Integer.parseInt(experienceField.getText()));
            newCoach.setTeamAssigned(teamComboBox.getValue().getTeamID());
            
            boolean success = coachDAO.insertCoach(newCoach);
            
            if (success) {
                coachList.add(newCoach);
                clearFields();
                showAlert("Success", "Coach added successfully.");
            } else {
                showError("Add Failed", "Could not add coach.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error adding coach: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch(ActionEvent event) {
        String searchText = searchField.getText().toLowerCase();
        
        if (searchText.isEmpty()) {
            coachTable.setItems(coachList);
            return;
        }
        
        ObservableList<Coach> filteredList = FXCollections.observableArrayList();
        
        for (Coach coach : coachList) {
            if (String.valueOf(coach.getUserID()).contains(searchText) || 
                String.valueOf(coach.getExperience()).contains(searchText)) {
                filteredList.add(coach);
            }
        }
        
        coachTable.setItems(filteredList);
    }
    
    private boolean validateInputs() {
        StringBuilder errorMessage = new StringBuilder();
        
        if (userIDField.getText().isEmpty()) {
            errorMessage.append("User ID is required.\n");
        } else {
            try {
                Integer.parseInt(userIDField.getText());
            } catch (NumberFormatException e) {
                errorMessage.append("User ID must be a number.\n");
            }
        }
        
        if (experienceField.getText().isEmpty()) {
            errorMessage.append("Experience is required.\n");
        } else {
            try {
                int experience = Integer.parseInt(experienceField.getText());
                if (experience < 0) {
                    errorMessage.append("Experience must be a positive number.\n");
                }
            } catch (NumberFormatException e) {
                errorMessage.append("Experience must be a number.\n");
            }
        }
        
        if (teamComboBox.getValue() == null) {
            errorMessage.append("Team is required.\n");
        }
        
        if (errorMessage.length() > 0) {
            showError("Invalid Inputs", errorMessage.toString());
            return false;
        }
        
        return true;
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void showError(String title, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}