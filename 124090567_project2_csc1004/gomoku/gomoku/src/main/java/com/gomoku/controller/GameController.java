package com.gomoku.controller;

import com.gomoku.model.GameBoard;
import com.gomoku.model.GameState;
import com.gomoku.model.Player;
import com.gomoku.model.Stone;
import com.gomoku.util.GameSerializer;
import com.gomoku.view.BoardView;
import com.gomoku.view.GameInfoView;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.FileChooser;

import java.io.File;

public class GameController {
    private GameState gameState;
    private BoardView boardView;
    private GameInfoView gameInfoView;
    private TimerController timerController;
    private AIController aiController;

    public GameController() {
        this.gameState = new GameState();
        this.timerController = new TimerController(this);
        this.aiController = new AIController();
    }

    public void setBoardView(BoardView boardView) {
        this.boardView = boardView;
    }

    public void setGameInfoView(GameInfoView gameInfoView) {
        this.gameInfoView = gameInfoView;
    }

    public GameState getGameState() {
        return gameState;
    }

    public void initGame() {
        // Start the timer
        timerController.startTimer();

        // Update views
        updateViews();

        // Check if AI should make first move (if black is AI)
        checkAndMakeAIMove();
    }

    public void cleanup() {
        timerController.stopTimer();
    }

    public void placeStone(int row, int col) {
        // If game is over, do nothing
        if (gameState.isGameOver()) {
            showAlert("Game Over", "The game is already over. Please start a new game.");
            return;
        }

        Player currentPlayer = gameState.getCurrentPlayer();
        Stone.StoneColor currentColor = currentPlayer.getColor();
        GameBoard gameBoard = gameState.getGameBoard();

        // Check if position is valid
        if (!gameBoard.isValidPosition(row, col)) {
            return;
        }

        // Check if position is empty
        if (gameBoard.getStoneAt(row, col) != Stone.StoneColor.NONE) {
            if (gameState.getGameMode() == GameState.GameMode.INVISIBLE && !gameState.isBoardVisible()) {
                // In invisible mode, handle invalid move
                if (currentPlayer.useInvalidMove()) {
                    showAlert("Invalid Move", "There is already a stone at this position. You have " +
                            currentPlayer.getInvalidMovesLeft() + " invalid moves left.");
                } else {
                    showAlert("Invalid Move", "You have used all your invalid moves. Switching player.");
                    gameState.switchPlayer();
                    updateViews();
                }
            } else {
                showAlert("Invalid Move", "There is already a stone at this position.");
            }
            return;
        }

        // Place the stone
        if (gameBoard.placeStone(row, col, currentColor)) {
            // Increment move count
            currentPlayer.incrementMoveCount();

            // Check for win
            int rowLength = gameBoard.getLongestRow(currentColor, row, col);
            currentPlayer.updateMaxRowLength(rowLength);

            if (gameBoard.checkWin(row, col, currentColor)) {
                gameState.setGameOver(currentPlayer);
                showAlert("Game Over", "Player " + (currentColor == Stone.StoneColor.BLACK ? "Black" : "White") + " wins!");
            } else {
                // Switch player
                gameState.switchPlayer();

                // Check if AI should make a move
                checkAndMakeAIMove();
            }

            // Update views
            updateViews();
        }
    }

    private void checkAndMakeAIMove() {
        // If game is over or current player is not AI, return
        if (gameState.isGameOver() || !gameState.isCurrentPlayerAI()) {
            return;
        }

        // Delay AI move to enhance user experience
        new Thread(() -> {
            try {
                // Delay a bit to let player see state changes
                Thread.sleep(500);

                // Calculate AI move
                Player currentPlayer = gameState.getCurrentPlayer();
                Stone.StoneColor aiColor = currentPlayer.getColor();
                GameBoard gameBoard = gameState.getGameBoard();

                int[] aiMove = aiController.calculateMove(gameBoard, aiColor);

                if (aiMove != null) {
                    // Execute UI updates on JavaFX application thread
                    Platform.runLater(() -> {
                        placeStone(aiMove[0], aiMove[1]);
                    });
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void updateViews() {
        if (boardView != null) {
            boardView.update();
        }

        if (gameInfoView != null) {
            gameInfoView.update();
        }
    }

    public void resetGame() {
        gameState.reset();
        timerController.resetTimer();
        updateViews();

        // Check if AI should make first move
        checkAndMakeAIMove();
    }

    public void exitGame() {
        Platform.exit();
    }

    public void toggleGameMode() {
        if (gameState.getGameMode() == GameState.GameMode.NORMAL) {
            gameState.setGameMode(GameState.GameMode.INVISIBLE);
        } else {
            gameState.setGameMode(GameState.GameMode.NORMAL);
        }
        updateViews();
    }

    public void toggleBoardVisibility() {
        if (gameState.getGameMode() == GameState.GameMode.INVISIBLE) {
            Player currentPlayer = gameState.getCurrentPlayer();

            if (currentPlayer.getViewChancesLeft() > 0) {
                boolean success = currentPlayer.useViewChance();
                if (success) {
                    gameState.setBoardVisible(true);
                    updateViews();
                    showAlert("Board Visibility", "You have " + currentPlayer.getViewChancesLeft() +
                            " view chances left. Board will hide again after your move.");
                }
            } else {
                showAlert("No View Chances", "You have used all your chances to view the board.");
            }
        }
    }

    public void toggleBlackAI() {
        gameState.setBlackIsAI(!gameState.isBlackAI());
        checkAndMakeAIMove();
        updateViews();
    }

    public void toggleWhiteAI() {
        gameState.setWhiteIsAI(!gameState.isWhiteAI());
        checkAndMakeAIMove();
        updateViews();
    }

    public void saveGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Game");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gomoku Save Files", "*.gomoku")
        );

        File file = fileChooser.showSaveDialog(null);
        if (file != null) {
            boolean success = GameSerializer.saveGame(gameState, file);
            if (success) {
                showAlert("Save Successful", "Game saved successfully.");
            } else {
                showAlert("Save Failed", "Failed to save game.");
            }
        }
    }

    public void loadGame() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Game");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gomoku Save Files", "*.gomoku")
        );

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            GameState loadedState = GameSerializer.loadGame(file);
            if (loadedState != null) {
                this.gameState = loadedState;
                timerController.resetTimer();
                updateViews();
                showAlert("Load Successful", "Game loaded successfully.");

                // Check if AI should make a move after loading
                checkAndMakeAIMove();
            } else {
                showAlert("Load Failed", "Failed to load game.");
            }
        }
    }

    public void timeExpired() {
        if (!gameState.isGameOver()) {
            showAlert("Time Expired", "Time's up! Switching to next player.");
            gameState.switchPlayer();
            updateViews();

            // Check if AI should make a move after time expires
            checkAndMakeAIMove();
        }
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}