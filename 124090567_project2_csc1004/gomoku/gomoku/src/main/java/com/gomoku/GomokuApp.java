package com.gomoku;

import com.gomoku.controller.GameController;
import com.gomoku.view.BoardView;
import com.gomoku.view.GameInfoView;
import com.gomoku.view.GameMenuBar;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GomokuApp extends Application {

    private GameController gameController;

    @Override
    public void start(Stage primaryStage) {
        // Initialize game controller
        gameController = new GameController();
        
        // Create UI components
        BoardView boardView = new BoardView(gameController);
        GameInfoView gameInfoView = new GameInfoView(gameController);
        GameMenuBar menuBar = new GameMenuBar(gameController);
        
        // Register views with controller
        gameController.setBoardView(boardView);
        gameController.setGameInfoView(gameInfoView);
        
        // Create layout
        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(boardView);
        root.setRight(gameInfoView);
        
        // Set padding
        BorderPane.setMargin(boardView, new Insets(15));
        BorderPane.setMargin(gameInfoView, new Insets(15));
        
        // Create scene
        Scene scene = new Scene(root, 1200, 700);
        scene.getStylesheets().add(getClass().getResource("/styles/style.css").toExternalForm());
        
        // Set up stage
        primaryStage.setTitle("Gomoku Game");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
        
        // Initialize the game
        gameController.initGame();
    }

    @Override
    public void stop() {
        // Cleanup when application closes
        if (gameController != null) {
            gameController.cleanup();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}