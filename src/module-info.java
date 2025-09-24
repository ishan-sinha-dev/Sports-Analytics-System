module SportsAnalyticsSystem {    // Changed from com.sports to match project name
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    
    opens com.sports.controller to javafx.fxml, javafx.graphics, javafx.base;
    opens com.sports.model to javafx.base;
    opens com.sports.view to javafx.fxml;
    
    exports com.sports;
    exports com.sports.controller;
    exports com.sports.model;
}