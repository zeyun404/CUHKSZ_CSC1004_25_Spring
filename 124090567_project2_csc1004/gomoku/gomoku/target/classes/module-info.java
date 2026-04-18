module com.gomoku {
    requires javafx.controls;
    requires javafx.fxml;
    
    opens com.gomoku to javafx.fxml;
    exports com.gomoku;
    exports com.gomoku.controller;
    exports com.gomoku.model;
    exports com.gomoku.view;
    exports com.gomoku.util;
}