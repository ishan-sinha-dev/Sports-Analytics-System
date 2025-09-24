package com.sports.controller;

import com.sports.connector.DatabaseConnection;
import com.sports.dao.AnalystDAO;
import com.sports.dao.UserDAO;
import com.sports.model.Analyst;
import com.sports.model.User;
import com.sports.util.AlertUtil;
import com.sports.util.ValidationUtil;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controller class for managing Analyst operations in the UI.
 * This class handles the interaction between the Analyst view and the DAO layer.
 */
public class AnalystController implements Initializable {

    @FXML
    private TableView<Analyst> analystTable;
    
    @FXML
    private TableColumn<Analyst, Integer> userIdColumn;
    
    @FXML
    private TableColumn<Analyst, String> areaOfExpertiseColumn;
    
    @FXML
    private ComboBox<User> userComboBox;
    
    @FXML
    private TextField areaOfExpertiseField;
    
    @FXML
    private Button addButton;
    
    @FXML
    private Button updateButton;
    
    @FXML
    private Button deleteButton;
    
    @FXML
    private Button clearButton;
    
    private AnalystDAO analystDAO;
    private UserDAO userDAO;
    private ObservableList<Analyst> analystList;
    
    /**
     * Initialize the controller.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        analystDAO = new AnalystDAO();
        userDAO = new UserDAO();
        
        // Set up the table columns
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userID"));
        areaOfExpertiseColumn.setCellValueFactory(new PropertyValueFactory<>("areaOfExpertise"));
        
        // Load the analyst data
        loadAnalystData();
        
        // Load available users who are not already analysts
        loadAvailableUsers();
        
        // Set up table selection listener
        analystTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                // Populate fields with selected analyst data
                for (User user : userComboBox.getItems()) {
                    if (user.getUserID() == newSelection.getUserID()) {
                        userComboBox.setValue(user);
                        break;
                    }
                }
                areaOfExpertiseField.setText(newSelection.getAreaOfExpertise());
                
                // Enable update and delete buttons
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            }
        });
    }
    
    /**
     * Load analyst data from the database into the table.
     */
    private void loadAnalystData() {
        try {
            List<Analyst> analysts = analystDAO.getAllAnalysts();
            analystList = FXCollections.observableArrayList(analysts);
            analystTable.setItems(analystList);
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load analyst data", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Load available users who are not already analysts into the combo box.
     */
    private void loadAvailableUsers() {
        try {
            List<User> allUsers = userDAO.getAllUsers();
            List<Analyst> analysts = analystDAO.getAllAnalysts();
            
            // Remove users who are already analysts
            for (Analyst analyst : analysts) {
                allUsers.removeIf(user -> user.getUserID() == analyst.getUserID());
            }
            
            userComboBox.setItems(FXCollections.observableArrayList(allUsers));
        } catch (SQLException e) {
            AlertUtil.showError("Database Error", "Failed to load user data", e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle add button click event.
     */
    @FXML
    private void handleAddButton(ActionEvent event) {
        if (validateInput()) {
            try {
                User selectedUser = userComboBox.getValue();
                
                Analyst analyst = new Analyst();
                analyst.setUserID(selectedUser.getUserID());
                analyst.setAreaOfExpertise(areaOfExpertiseField.getText().trim());
                
                boolean success = analystDAO.insertAnalyst(analyst);
                
                if (success) {
                    AlertUtil.showInfo("Success", "Analyst Added", 
                            "Analyst has been successfully added.");
                    
                    // Refresh data
                    loadAnalystData();
                    loadAvailableUsers();
                    clearFields();
                } else {
                    AlertUtil.showError("Error", "Add Failed", 
                            "Failed to add analyst. Please try again.");
                }
            } catch (SQLException e) {
                AlertUtil.showError("Database Error", "Failed to add analyst", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Handle update button click event.
     */
    @FXML
    private void handleUpdateButton(ActionEvent event) {
        Analyst selectedAnalyst = analystTable.getSelectionModel().getSelectedItem();
        
        if (selectedAnalyst == null) {
            AlertUtil.showWarning("Warning", "No Selection", 
                    "Please select an analyst to update.");
            return;
        }
        
        if (validateInput()) {
            try {
                // Update the selected analyst's area of expertise
                selectedAnalyst.setAreaOfExpertise(areaOfExpertiseField.getText().trim());
                
                // We need an update method in the DAO which we'll implement
                boolean success = updateAnalyst(selectedAnalyst);
                
                if (success) {
                    AlertUtil.showInfo("Success", "Analyst Updated", 
                            "Analyst has been successfully updated.");
                    
                    // Refresh data
                    loadAnalystData();
                    clearFields();
                } else {
                    AlertUtil.showError("Error", "Update Failed", 
                            "Failed to update analyst. Please try again.");
                }
            } catch (SQLException e) {
                AlertUtil.showError("Database Error", "Failed to update analyst", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Update analyst in the database.
     * This method is not in the DAO but would be useful to have.
     */
    private boolean updateAnalyst(Analyst analyst) throws SQLException {
        String query = "UPDATE ANALYST SET AreaOfExpertise = ? WHERE UserID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, analyst.getAreaOfExpertise());
            stmt.setInt(2, analyst.getUserID());
            return stmt.executeUpdate() > 0;
        }
    }
    
    /**
     * Handle delete button click event.
     */
    @FXML
    private void handleDeleteButton(ActionEvent event) {
        Analyst selectedAnalyst = analystTable.getSelectionModel().getSelectedItem();
        
        if (selectedAnalyst == null) {
            AlertUtil.showWarning("Warning", "No Selection", 
                    "Please select an analyst to delete.");
            return;
        }
        
        boolean confirmation = AlertUtil.showConfirmation("Confirmation", "Delete Analyst", 
                "Are you sure you want to delete this analyst?");
        
        if (confirmation) {
            try {
                boolean success = analystDAO.deleteAnalyst(selectedAnalyst.getUserID());
                
                if (success) {
                    AlertUtil.showInfo("Success", "Analyst Deleted", 
                            "Analyst has been successfully deleted.");
                    
                    // Refresh data
                    loadAnalystData();
                    loadAvailableUsers();
                    clearFields();
                } else {
                    AlertUtil.showError("Error", "Delete Failed", 
                            "Failed to delete analyst. Please try again.");
                }
            } catch (SQLException e) {
                AlertUtil.showError("Database Error", "Failed to delete analyst", e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Handle clear button click event.
     */
    @FXML
    private void handleClearButton(ActionEvent event) {
        clearFields();
    }
    
    /**
     * Clear input fields and selection.
     */
    private void clearFields() {
        userComboBox.setValue(null);
        areaOfExpertiseField.clear();
        analystTable.getSelectionModel().clearSelection();
        
        // Disable update and delete buttons
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }
    
    /**
     * Validate user input.
     */
    private boolean validateInput() {
        StringBuilder errorMessage = new StringBuilder();
        
        if (userComboBox.getValue() == null) {
            errorMessage.append("Please select a user.\n");
        }
        
        String areaOfExpertise = areaOfExpertiseField.getText().trim();
        if (areaOfExpertise.isEmpty()) {
            errorMessage.append("Area of expertise cannot be empty.\n");
        } else if (!ValidationUtil.isNotEmpty(areaOfExpertise)) {
            errorMessage.append("Area of expertise contains invalid characters.\n");
        }
        
        if (errorMessage.length() > 0) {
            AlertUtil.showWarning("Validation Error", "Please correct the following errors:", 
                    errorMessage.toString());
            return false;
        }
        
        return true;
    }
    
    /**
     * Refresh the analyst data.
     * Can be called from other controllers.
     */
    public void refreshData() {
        loadAnalystData();
        loadAvailableUsers();
    }
}