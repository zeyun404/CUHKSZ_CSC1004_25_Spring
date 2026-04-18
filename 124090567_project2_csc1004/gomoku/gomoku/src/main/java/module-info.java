module com.gomoku.gomoku {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    
    exports com.gomoku to javafx.graphics;
    opens com.gomoku to javafx.fxml;
}