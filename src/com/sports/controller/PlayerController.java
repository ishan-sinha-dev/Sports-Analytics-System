package com.sports.controller;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

import com.sports.dao.PlayerDAO;
import com.sports.dao.TeamDAO;
import com.sports.model.Player;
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

public class PlayerController implements Initializable {
    
    @FXML private TableView<Player> playerTable;
    @FXML private TableColumn<Player, Integer> idColumn;
    @FXML private TableColumn<Player, String> nameColumn;
    @FXML private TableColumn<Player, Integer> ageColumn;
    @FXML private TableColumn<Player, String> roleColumn;
    @FXML private TableColumn<Player, Integer> rankingColumn;
    @FXML private TableColumn<Player, String> teamColumn;
    
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField ageField;
    @FXML private ComboBox<String> roleComboBox;
    @FXML private TextField rankingField;
    @FXML private ComboBox<Team> teamComboBox;
    @FXML private TextField searchField;
    
    private PlayerDAO playerDAO;
    private TeamDAO teamDAO;
    private ObservableList<Player> playerList;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize DAOs
        playerDAO = new PlayerDAO();
        teamDAO = new TeamDAO();
        
        // Initialize columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("playerID"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        ageColumn.setCellValueFactory(new PropertyValueFactory<>("age"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        rankingColumn.setCellValueFactory(new PropertyValueFactory<>("ranking"));
        teamColumn.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        
        // Initialize role combo box
        roleComboBox.setItems(FXCollections.observableArrayList(
                "Batsman", "Bowler", "All-rounder", "Wicket-keeper"));
        
        // Load teams for team combo box
        loadTeams();
        
        // Load initial player data
        loadPlayers();
        
        // Set up table selection listener
        playerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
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
    
    private void loadPlayers() {
        try {
            List<Player> players = playerDAO.getAllPlayers();
            playerList = FXCollections.observableArrayList(players);
            playerTable.setItems(playerList);
        } catch (SQLException e) {
            showError("Database Error", "Error loading players: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void populateFields(Player player) {
        idField.setText(String.valueOf(player.getPlayerID()));
        nameField.setText(player.getName());
        ageField.setText(String.valueOf(player.getAge()));
        roleComboBox.setValue(player.getRole());
        rankingField.setText(String.valueOf(player.getRanking()));
        
        // Find and select the correct team in the combo box
        for (Team team : teamComboBox.getItems()) {
            if (team.getTeamID() == player.getTeamID()) {
                teamComboBox.setValue(team);
                break;
            }
        }
    }
    
    @FXML
    private void handleClear(ActionEvent event) {
        clearFields();
        playerTable.getSelectionModel().clearSelection();
    }
    
    private void clearFields() {
        idField.clear();
        nameField.clear();
        ageField.clear();
        roleComboBox.getSelectionModel().clearSelection();
        rankingField.clear();
        teamComboBox.getSelectionModel().clearSelection();
    }
    
    @FXML
    private void handleDelete(ActionEvent event) {
        Player selectedPlayer = playerTable.getSelectionModel().getSelectedItem();
        
        if (selectedPlayer == null) {
            showAlert("No Selection", "Please select a player to delete.");
            return;
        }
        
        try {
            boolean success = playerDAO.deletePlayer(selectedPlayer.getPlayerID());
            
            if (success) {
                playerList.remove(selectedPlayer);
                clearFields();
                showAlert("Success", "Player deleted successfully.");
            } else {
                showError("Delete Failed", "Could not delete player.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error deleting player: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleUpdate(ActionEvent event) {
        Player selectedPlayer = playerTable.getSelectionModel().getSelectedItem();
        
        if (selectedPlayer == null) {
            showAlert("No Selection", "Please select a player to update.");
            return;
        }
        
        if (!validateInputs()) {
            return;
        }
        
        try {
            int oldPlayerID = selectedPlayer.getPlayerID(); // Store the old ID
            
            // Update player object with form values
            selectedPlayer.setPlayerID(Integer.parseInt(idField.getText())); // Set the new ID
            selectedPlayer.setName(nameField.getText());
            selectedPlayer.setAge(Integer.parseInt(ageField.getText()));
            selectedPlayer.setRole(roleComboBox.getValue());
            selectedPlayer.setRanking(Integer.parseInt(rankingField.getText()));
            selectedPlayer.setTeamID(teamComboBox.getValue().getTeamID());
            
            boolean success = playerDAO.updatePlayer(selectedPlayer, oldPlayerID);
            
            if (success) {
                // Refresh the table
                int index = playerList.indexOf(selectedPlayer);
                playerList.set(index, selectedPlayer);
                playerTable.refresh();
                
                showAlert("Success", "Player updated successfully.");
            } else {
                showError("Update Failed", "Could not update player.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error updating player: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleAdd(ActionEvent event) {
        if (!validateInputs()) {
            return;
        }
        
        try {
            // Create new player from form
            Player newPlayer = new Player();
            newPlayer.setPlayerID(Integer.parseInt(idField.getText()));
            newPlayer.setName(nameField.getText());
            newPlayer.setAge(Integer.parseInt(ageField.getText()));
            newPlayer.setRole(roleComboBox.getValue());
            newPlayer.setRanking(Integer.parseInt(rankingField.getText()));
            newPlayer.setTeamID(teamComboBox.getValue().getTeamID());
            
            boolean success = playerDAO.insertPlayer(newPlayer);
            
            if (success) {
                playerList.add(newPlayer);
                clearFields();
                showAlert("Success", "Player added successfully.");
            } else {
                showError("Add Failed", "Could not add player.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error adding player: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch(ActionEvent event) {
        String searchText = searchField.getText().toLowerCase();
        
        if (searchText.isEmpty()) {
            playerTable.setItems(playerList);
            return;
        }
        
        ObservableList<Player> filteredList = FXCollections.observableArrayList();
        
        for (Player player : playerList) {
            if (player.getName().toLowerCase().contains(searchText)) {
                filteredList.add(player);
            }
        }
        
        playerTable.setItems(filteredList);
    }
    
    @FXML
    private void handleAdvancedSearch(ActionEvent event) {
        // This would open a more advanced search dialog
        showAlert("Not Implemented", "Advanced search is not implemented yet.");
    }
    
    private boolean validateInputs() {
        StringBuilder errorMessage = new StringBuilder();
        
        if (idField.getText().isEmpty()) {
            errorMessage.append("Player ID is required.\n");
        } else {
            try {
                Integer.parseInt(idField.getText());
            } catch (NumberFormatException e) {
                errorMessage.append("Player ID must be a number.\n");
            }
        }
        
        if (nameField.getText().isEmpty()) {
            errorMessage.append("Name is required.\n");
        }
        
        if (ageField.getText().isEmpty()) {
            errorMessage.append("Age is required.\n");
        } else {
            try {
                int age = Integer.parseInt(ageField.getText());
                if (age < 15 || age > 45) {
                    errorMessage.append("Age must be between 15 and 45.\n");
                }
            } catch (NumberFormatException e) {
                errorMessage.append("Age must be a number.\n");
            }
        }
        
        if (roleComboBox.getValue() == null) {
            errorMessage.append("Role is required.\n");
        }
        
        if (rankingField.getText().isEmpty()) {
            errorMessage.append("Ranking is required.\n");
        } else {
            try {
                int ranking = Integer.parseInt(rankingField.getText());
                if (ranking < 1 || ranking > 10) {
                    errorMessage.append("Ranking must be between 1 and 10.\n");
                }
            } catch (NumberFormatException e) {
                errorMessage.append("Ranking must be a number.\n");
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