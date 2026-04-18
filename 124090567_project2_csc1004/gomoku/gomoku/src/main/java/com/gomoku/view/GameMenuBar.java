package com.gomoku.view;

import com.gomoku.controller.GameController;
import com.gomoku.model.GameState;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;

public class GameMenuBar extends HBox {
    private GameController gameController;
    
    private Button newGameButton;
    private Button saveGameButton;
    private Button loadGameButton;
    private Button toggleModeButton;
    private Button toggleBlackAIButton;
    private Button toggleWhiteAIButton;
    private Button exitButton;
    
    public GameMenuBar(GameController gameController) {
        this.gameController = gameController;
        
        // Set up the container
        setSpacing(10);
        setPadding(new Insets(10));
        setAlignment(Pos.CENTER_LEFT);
        setBackground(new Background(new BackgroundFill(Color.DARKGRAY, CornerRadii.EMPTY, Insets.EMPTY)));
        
        // Create buttons
        newGameButton = new Button("New Game");
        saveGameButton = new Button("Save Game");
        loadGameButton = new Button("Load Game");
        toggleModeButton = new Button("Toggle Invisible Mode");
        toggleBlackAIButton = new Button("Toggle Black AI");
        toggleWhiteAIButton = new Button("Toggle White AI");
        exitButton = new Button("Exit");
        
        // Style buttons
        styleButton(newGameButton);
        styleButton(saveGameButton);
        styleButton(loadGameButton);
        styleButton(toggleModeButton);
        styleButton(toggleBlackAIButton);
        styleButton(toggleWhiteAIButton);
        styleButton(exitButton);
        
        // Add event handlers
        newGameButton.setOnAction(e -> gameController.resetGame());
        saveGameButton.setOnAction(e -> gameController.saveGame());
        loadGameButton.setOnAction(e -> gameController.loadGame());
        toggleModeButton.setOnAction(e -> gameController.toggleGameMode());
        toggleBlackAIButton.setOnAction(e -> gameController.toggleBlackAI());
        toggleWhiteAIButton.setOnAction(e -> gameController.toggleWhiteAI());
        exitButton.setOnAction(e -> gameController.exitGame());
        
        // Add buttons to the container
        getChildren().addAll(
            newGameButton, saveGameButton, loadGameButton, 
            toggleModeButton, toggleBlackAIButton, toggleWhiteAIButton, exitButton
        );
    }
    
    private void styleButton(Button button) {
        button.setPrefWidth(120);
        button.setPrefHeight(30);
        button.setFocusTraversable(false);
    }
}