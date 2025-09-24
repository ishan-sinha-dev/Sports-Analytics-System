package com.sports.util;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

/**
 * Utility class for creating and displaying JavaFX alerts in the Sports Analytics System.
 */
public class AlertUtil {
    
    /**
     * Displays an information alert
     * @param title Alert title
     * @param header Alert header (can be null)
     * @param content Alert content message
     */
    public static void showInfo(String title, String header, String content) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Displays an error alert
     * @param title Alert title
     * @param header Alert header (can be null)
     * @param content Alert content message
     */
    public static void showError(String title, String header, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Displays a warning alert
     * @param title Alert title
     * @param header Alert header (can be null)
     * @param content Alert content message
     */
    public static void showWarning(String title, String header, String content) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    /**
     * Displays a confirmation alert and returns the user's choice
     * @param title Alert title
     * @param header Alert header (can be null)
     * @param content Alert content message
     * @return true if the user confirmed, false otherwise
     */
    public static boolean showConfirmation(String title, String header, String content) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    /**
     * Displays a detailed error dialog with exception details
     * @param title Alert title
     * @param header Alert header (can be null)
     * @param content Alert content message
     * @param ex Exception to display
     */
    public static void showException(String title, String header, String content, Throwable ex) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        
        // Create expandable Exception section
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        ex.printStackTrace(pw);
        String exceptionText = sw.toString();
        
        TextArea textArea = new TextArea(exceptionText);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        GridPane.setVgrow(textArea, Priority.ALWAYS);
        GridPane.setHgrow(textArea, Priority.ALWAYS);
        
        GridPane expContent = new GridPane();
        expContent.setMaxWidth(Double.MAX_VALUE);
        expContent.add(textArea, 0, 0);
        
        // Set expandable Exception into the dialog pane
        alert.getDialogPane().setExpandableContent(expContent);
        alert.showAndWait();
    }
    
    /**
     * Displays a not implemented feature alert
     */
    public static void showNotImplemented() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Not Implemented");
        alert.setHeaderText(null);
        alert.setContentText("This feature is not implemented yet.");
        alert.showAndWait();
    }
    
    /**
     * Displays a success message alert
     * @param message Success message to display
     */
    public static void showSuccess(String message) {
        showInfo("Success", null, message);
    }
    
    /**
     * Displays the application's about dialog
     */
    public static void showAbout() {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("About Sports Analytics System");
        alert.setHeaderText("Sports Analytics System v1.0");
        alert.setContentText("A database application for managing sports data and analytics.\n\n" +
                           "Created by: DBMS Project Team\n" +
                           "Harsh Mate, Ishan Sinha, Jeel Patel, Jiya Tyagi");
        alert.showAndWait();
    }
    
    /**
     * Displays a validation error message
     * @param message Validation error message
     */
    public static void showValidationError(String message) {
        showError("Validation Error", null, message);
    }
    
    /**
     * Displays a database error message
     * @param operation Operation that was being performed
     * @param ex Exception that occurred
     */
    public static void showDatabaseError(String operation, Exception ex) {
        showException("Database Error", 
                    "An error occurred while " + operation, 
                    "Please check your database connection or contact support.", 
                    ex);
    }
    
    /**
     * Creates and returns a custom alert for more complex scenarios
     * @param type Alert type
     * @param title Alert title
     * @param header Alert header (can be null)
     * @param content Alert content message
     * @return Alert object
     */
    public static Alert createAlert(AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        return alert;
    }
}