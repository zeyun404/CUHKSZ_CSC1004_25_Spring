package com.gomoku.view;

import com.gomoku.controller.GameController;
import com.gomoku.model.GameState;
import com.gomoku.model.Player;
import com.gomoku.model.Stone;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class GameInfoView extends VBox {
    private GameController gameController;
    
    private Label titleLabel;
    private Label blackPlayerLabel;
    private Label whitePlayerLabel;
    private Label blackMovesLabel;
    private Label whiteMovesLabel;
    private Label blackMaxRowLabel;
    private Label whiteMaxRowLabel;
    private Label blackAILabel;
    private Label whiteAILabel;
    private Label currentPlayerLabel;
    private Circle playerCircle;
    private Label timerLabel;
    private Label modeLabel;
    private Label viewChancesLabel;
    private Label invalidMovesLabel;
    
    private Button viewBoardButton;
    
    public GameInfoView(GameController gameController) {
        this.gameController = gameController;
        
        // Set up the container
        setSpacing(15);
        setPadding(new Insets(20));
        setMinWidth(300);
        setBackground(new Background(new BackgroundFill(Color.LIGHTGRAY, CornerRadii.EMPTY, Insets.EMPTY)));
        setAlignment(Pos.TOP_CENTER);
        
        // Create components
        createComponents();
        
        // Initialize the view
        update();
    }
    
    private void createComponents() {
        // Title
        titleLabel = new Label("Game Information");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        // Player information
        blackPlayerLabel = new Label("Black Player");
        blackPlayerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        whitePlayerLabel = new Label("White Player");
        whitePlayerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        blackMovesLabel = new Label("Moves: 0");
        whiteMovesLabel = new Label("Moves: 0");
        
        blackMaxRowLabel = new Label("Max Row: 0");
        whiteMaxRowLabel = new Label("Max Row: 0");
        
        // AI status
        blackAILabel = new Label("AI: Off");
        whiteAILabel = new Label("AI: Off");
        
        // Current player
        HBox currentPlayerBox = new HBox(10);
        currentPlayerBox.setAlignment(Pos.CENTER);
        currentPlayerLabel = new Label("Current Player: ");
        playerCircle = new Circle(10, Color.BLACK);
        currentPlayerBox.getChildren().addAll(currentPlayerLabel, playerCircle);
        
        // Timer
        timerLabel = new Label("Time Left: 30.0s");
        
        // Game mode
        modeLabel = new Label("Mode: Normal");
        
        // Invisible mode info
        viewChancesLabel = new Label("View Chances: 3");
        invalidMovesLabel = new Label("Invalid Moves Left: 3");
        
        // View board button
        viewBoardButton = new Button("View Board");
        viewBoardButton.setOnAction(e -> gameController.toggleBoardVisibility());
        
        // Add all components
        getChildren().addAll(
            titleLabel,
            new Separator(),
            blackPlayerLabel,
            blackMovesLabel,
            blackMaxRowLabel,
            blackAILabel,
            new Separator(),
            whitePlayerLabel,
            whiteMovesLabel,
            whiteMaxRowLabel,
            whiteAILabel,
            new Separator(),
            currentPlayerBox,
            timerLabel,
            new Separator(),
            modeLabel,
            viewChancesLabel,
            invalidMovesLabel,
            viewBoardButton
        );
        
        // Hide invisible mode components initially
        viewChancesLabel.setVisible(false);
        invalidMovesLabel.setVisible(false);
        viewBoardButton.setVisible(false);
    }
    
    public void update() {
        GameState gameState = gameController.getGameState();
        Player blackPlayer = gameState.getBlackPlayer();
        Player whitePlayer = gameState.getWhitePlayer();
        Player currentPlayer = gameState.getCurrentPlayer();
        
        // Update player info
        blackMovesLabel.setText("Moves: " + blackPlayer.getMoveCount());
        whiteMovesLabel.setText("Moves: " + whitePlayer.getMoveCount());
        
        blackMaxRowLabel.setText("Max Row: " + blackPlayer.getMaxRowLength());
        whiteMaxRowLabel.setText("Max Row: " + whitePlayer.getMaxRowLength());
        
        // Update AI status
        blackAILabel.setText("AI: " + (gameState.isBlackAI() ? "On" : "Off"));
        whiteAILabel.setText("AI: " + (gameState.isWhiteAI() ? "On" : "Off"));
        
        // Update current player indicator
        if (currentPlayer.getColor() == Stone.StoneColor.BLACK) {
            playerCircle.setFill(Color.BLACK);
            playerCircle.setStroke(null);
        } else {
            playerCircle.setFill(Color.WHITE);
            playerCircle.setStroke(Color.BLACK);
        }
        
        // Update timer
        long timeLeft = currentPlayer.getTimeLeft();
        timerLabel.setText(String.format("Time Left: %.1fs", timeLeft / 1000.0));
        
        // Update game mode info
        if (gameState.getGameMode() == GameState.GameMode.INVISIBLE) {
            modeLabel.setText("Mode: Invisible");
            viewChancesLabel.setVisible(true);
            invalidMovesLabel.setVisible(true);
            viewBoardButton.setVisible(true);
            
            viewChancesLabel.setText("View Chances: " + currentPlayer.getViewChancesLeft());
            invalidMovesLabel.setText("Invalid Moves Left: " + currentPlayer.getInvalidMovesLeft());
        } else {
            modeLabel.setText("Mode: Normal");
            viewChancesLabel.setVisible(false);
            invalidMovesLabel.setVisible(false);
            viewBoardButton.setVisible(false);
        }
        
        // If game is over, update winner
        if (gameState.isGameOver()) {
            Player winner = gameState.getWinner();
            if (winner.getColor() == Stone.StoneColor.BLACK) {
                currentPlayerLabel.setText("Winner: Black");
            } else {
                currentPlayerLabel.setText("Winner: White");
            }
        } else {
            currentPlayerLabel.setText("Current Player:");
        }
    }
}