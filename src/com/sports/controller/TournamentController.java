package com.sports.controller;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

import com.sports.dao.TournamentDAO;
import com.sports.model.Tournament;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class TournamentController implements Initializable {
    
    @FXML private TableView<Tournament> tournamentTable;
    @FXML private TableColumn<Tournament, Integer> idColumn;
    @FXML private TableColumn<Tournament, String> nameColumn;
    @FXML private TableColumn<Tournament, String> locationColumn;
    @FXML private TableColumn<Tournament, LocalDate> startDateColumn;
    @FXML private TableColumn<Tournament, LocalDate> endDateColumn;
    
    @FXML private TextField idField;
    @FXML private TextField nameField;
    @FXML private TextField locationField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField searchField;
    
    private TournamentDAO tournamentDAO;
    private ObservableList<Tournament> tournamentList;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize DAOs
        tournamentDAO = new TournamentDAO();
        
        // Initialize columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("tournamentID"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        startDateColumn.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endDateColumn.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        
        // Load initial tournament data
        loadTournaments();
        
        // Set up table selection listener
        tournamentTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateFields(newSelection);
            }
        });
    }
    
    private void loadTournaments() {
        try {
            List<Tournament> tournaments = tournamentDAO.getAllTournaments();
            tournamentList = FXCollections.observableArrayList(tournaments);
            tournamentTable.setItems(tournamentList);
        } catch (SQLException e) {
            showError("Database Error", "Error loading tournaments: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void populateFields(Tournament tournament) {
        idField.setText(String.valueOf(tournament.getTournamentID()));
        nameField.setText(tournament.getName());
        locationField.setText(tournament.getLocation());
        startDatePicker.setValue(tournament.getStartDate().toLocalDate()); 
        endDatePicker.setValue(tournament.getEndDate().toLocalDate()); 
    }
    
    @FXML
    private void handleClear(ActionEvent event) {
        clearFields();
        tournamentTable.getSelectionModel().clearSelection();
    }
    
    private void clearFields() {
        idField.clear();
        nameField.clear();
        locationField.clear();
        startDatePicker.setValue(null);
        endDatePicker.setValue(null);
    }
    
    @FXML
    private void handleDelete(ActionEvent event) {
        Tournament selectedTournament = tournamentTable.getSelectionModel().getSelectedItem();
        
        if (selectedTournament == null) {
            showAlert("No Selection", "Please select a tournament to delete.");
            return;
        }
        
        try {
            boolean success = tournamentDAO.deleteTournament(selectedTournament.getTournamentID());
            
            if (success) {
                tournamentList.remove(selectedTournament);
                clearFields();
                showAlert("Success", "Tournament deleted successfully.");
            } else {
                showError("Delete Failed", "Could not delete tournament.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error deleting tournament: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleUpdate(ActionEvent event) {
        Tournament selectedTournament = tournamentTable.getSelectionModel().getSelectedItem();
        
        if (selectedTournament == null) {
            showAlert("No Selection", "Please select a tournament to update.");
            return;
        }
        
        if (!validateInputs()) {
            return;
        }
        
        try {
            // Update tournament object with form values
            selectedTournament.setName(nameField.getText());
            selectedTournament.setLocation(locationField.getText());
            selectedTournament.setStartDate(java.sql.Date.valueOf(startDatePicker.getValue())); 
            selectedTournament.setEndDate(java.sql.Date.valueOf(endDatePicker.getValue()));
            
            boolean success = tournamentDAO.updateTournament(selectedTournament);
            
            if (success) {
                // Refresh the table
                int index = tournamentList.indexOf(selectedTournament);
                tournamentList.set(index, selectedTournament);
                tournamentTable.refresh();
                
                showAlert("Success", "Tournament updated successfully.");
            } else {
                showError("Update Failed", "Could not update tournament.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error updating tournament: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleAdd(ActionEvent event) {
        if (!validateInputs()) {
            return;
        }
        
        try {
            // Create new tournament from form
            Tournament newTournament = new Tournament();
            newTournament.setTournamentID(Integer.parseInt(idField.getText()));
            newTournament.setName(nameField.getText());
            newTournament.setLocation(locationField.getText());
            newTournament.setStartDate(java.sql.Date.valueOf(startDatePicker.getValue())); // Convert LocalDate to java.sql.Date
            newTournament.setEndDate(java.sql.Date.valueOf(endDatePicker.getValue()));
            
            boolean success = tournamentDAO.insertTournament(newTournament);
            
            if (success) {
                tournamentList.add(newTournament);
                clearFields();
                showAlert("Success", "Tournament added successfully.");
            } else {
                showError("Add Failed", "Could not add tournament.");
            }
        } catch (SQLException e) {
            showError("Database Error", "Error adding tournament: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch(ActionEvent event) {
        String searchText = searchField.getText().toLowerCase();
        
        if (searchText.isEmpty()) {
            tournamentTable.setItems(tournamentList);
            return;
        }
        
        ObservableList<Tournament> filteredList = FXCollections.observableArrayList();
        
        for (Tournament tournament : tournamentList) {
            if (tournament.getName().toLowerCase().contains(searchText) || 
                tournament.getLocation().toLowerCase().contains(searchText)) {
                filteredList.add(tournament);
            }
        }
        
        tournamentTable.setItems(filteredList);
    }
    
    private boolean validateInputs() {
        StringBuilder errorMessage = new StringBuilder();
        
        if (idField.getText().isEmpty()) {
            errorMessage.append("Tournament ID is required.\n");
        } else {
            try {
                Integer.parseInt(idField.getText());
            } catch (NumberFormatException e) {
                errorMessage.append("Tournament ID must be a number.\n");
            }
        }
        
        if (nameField.getText().isEmpty()) {
            errorMessage.append("Name is required.\n");
        }
        
        if (locationField.getText().isEmpty()) {
            errorMessage.append("Location is required.\n");
        }
        
        if (startDatePicker.getValue() == null) {
            errorMessage.append("Start date is required.\n");
        }
        
        if (endDatePicker.getValue() == null) {
            errorMessage.append("End date is required.\n");
        } else if (startDatePicker.getValue() != null && 
                  endDatePicker.getValue().isBefore(startDatePicker.getValue())) {
            errorMessage.append("End date cannot be before start date.\n");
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