package com.sports.controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import com.sports.dao.TeamDAO;
import com.sports.model.Team;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class TeamController implements Initializable {
    
    @FXML private TableView<Team> teamTable;
    @FXML private TableColumn<Team, Integer> idColumn;
    @FXML private TableColumn<Team, String> nameColumn;
    @FXML private TableColumn<Team, Integer> squadSizeColumn;
    @FXML private TableColumn<Team, String> ownerColumn;
    
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField squadSizeField;
    @FXML private TextField ownerField;
    @FXML private TextField searchField;
    
    private final TeamDAO teamDAO = new TeamDAO();
    private ObservableList<Team> teamList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        loadTeams();
        setupTableSelection();
    }
    
    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("teamID"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        squadSizeColumn.setCellValueFactory(new PropertyValueFactory<>("squadSize"));
        ownerColumn.setCellValueFactory(new PropertyValueFactory<>("owner"));
    }
    
    private void setupTableSelection() {
        teamTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                idField.setText(String.valueOf(newSelection.getTeamID()));
                nameField.setText(newSelection.getName());
                squadSizeField.setText(String.valueOf(newSelection.getSquadSize()));
                ownerField.setText(newSelection.getOwner());
            }
        });
    }
    
    @FXML
    private void handleAdd() {
        try {
            Team team = new Team();
            if (!idField.getText().isEmpty()) {
                team.setTeamID(Integer.parseInt(idField.getText()));
            }
            team.setName(nameField.getText());
            team.setSquadSize(Integer.parseInt(squadSizeField.getText()));
            team.setOwner(ownerField.getText());
            
            if (teamDAO.insertTeam(team)) {
                showAlert("Success", "Team added successfully", Alert.AlertType.INFORMATION);
                loadTeams();
                clearFields();
            }
        } catch (SQLException e) {
            showAlert("Error", "Error adding team: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for ID and Squad Size", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleUpdate() {
        try {
            Team team = new Team();
            team.setTeamID(Integer.parseInt(idField.getText()));
            team.setName(nameField.getText());
            team.setSquadSize(Integer.parseInt(squadSizeField.getText()));
            team.setOwner(ownerField.getText());
            
            if (teamDAO.updateTeam(team)) {
                showAlert("Success", "Team updated successfully", Alert.AlertType.INFORMATION);
                loadTeams();
            }
        } catch (SQLException e) {
            showAlert("Error", "Error updating team: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for ID and Squad Size", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleDelete() {
        try {
            int teamId = Integer.parseInt(idField.getText());
            if (teamDAO.deleteTeam(teamId)) {
                showAlert("Success", "Team deleted successfully", Alert.AlertType.INFORMATION);
                loadTeams();
                clearFields();
            }
        } catch (SQLException e) {
            showAlert("Error", "Error deleting team: " + e.getMessage(), Alert.AlertType.ERROR);
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid team ID", Alert.AlertType.ERROR);
        }
    }
    
    @FXML
    private void handleClear() {
        clearFields();
    }
    
    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase();
        ObservableList<Team> filteredList = FXCollections.observableArrayList();
        
        for (Team team : teamList) {
            if (team.getName().toLowerCase().contains(searchText)) {
                filteredList.add(team);
            }
        }
        
        teamTable.setItems(filteredList);
    }
    
    private void loadTeams() {
        try {
            teamList.clear();
            teamList.addAll(teamDAO.getAllTeams());
            teamTable.setItems(teamList);
        } catch (SQLException e) {
            showAlert("Error", "Error loading teams: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    
    private void clearFields() {
        idField.clear();
        nameField.clear();
        squadSizeField.clear();
        ownerField.clear();
        searchField.clear();
        teamTable.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}