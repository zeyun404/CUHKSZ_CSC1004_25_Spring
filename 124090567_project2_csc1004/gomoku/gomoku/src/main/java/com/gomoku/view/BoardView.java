package com.gomoku.view;

import com.gomoku.controller.GameController;
import com.gomoku.model.GameBoard;
import com.gomoku.model.GameState;
import com.gomoku.model.Stone;

import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

public class BoardView extends StackPane {
    private static final int CELL_SIZE = 30;
    private static final int BOARD_MARGIN = 20;
    private static final int STONE_RADIUS = 14;
    private static final double CLICK_TOLERANCE = 12.0;
    
    private GameController gameController;
    private Canvas boardCanvas;
    private int canvasSize;
    
    public BoardView(GameController gameController) {
        this.gameController = gameController;
        this.canvasSize = CELL_SIZE * (GameBoard.BOARD_SIZE - 1) + BOARD_MARGIN * 2;
        
        // Create the canvas
        boardCanvas = new Canvas(canvasSize, canvasSize);
        
        // Set background
        setBackground(new Background(new BackgroundFill(Color.rgb(210, 180, 140), CornerRadii.EMPTY, Insets.EMPTY)));
        
        // Add canvas to the pane
        getChildren().add(boardCanvas);
        
        // Add mouse event handler
        boardCanvas.setOnMouseClicked(this::handleMouseClick);
        
        // Initial draw
        draw();
    }
    
    public void update() {
        draw();
    }
    
    private void draw() {
        GraphicsContext gc = boardCanvas.getGraphicsContext2D();
        GameState gameState = gameController.getGameState();
        
        // Clear the canvas
        gc.clearRect(0, 0, canvasSize, canvasSize);
        
        // Check if board should be visible in invisible mode
        if (gameState.getGameMode() == GameState.GameMode.INVISIBLE && !gameState.isBoardVisible()) {
            // Draw only the board grid without stones
            drawGrid(gc);
            return;
        }
        
        // Draw the board
        drawGrid(gc);
        drawStones(gc);
    }
    
    private void drawGrid(GraphicsContext gc) {
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1.0);
        
        // Draw the grid lines
        for (int i = 0; i < GameBoard.BOARD_SIZE; i++) {
            // Vertical lines
            double x = BOARD_MARGIN + i * CELL_SIZE;
            gc.strokeLine(x, BOARD_MARGIN, x, canvasSize - BOARD_MARGIN);
            
            // Horizontal lines
            double y = BOARD_MARGIN + i * CELL_SIZE;
            gc.strokeLine(BOARD_MARGIN, y, canvasSize - BOARD_MARGIN, y);
        }
        
        // Draw star points
        int[] starPoints = {3, 9, 15};
        for (int i : starPoints) {
            for (int j : starPoints) {
                double x = BOARD_MARGIN + i * CELL_SIZE;
                double y = BOARD_MARGIN + j * CELL_SIZE;
                gc.setFill(Color.BLACK);
                gc.fillOval(x - 3, y - 3, 6, 6);
            }
        }
    }
    
    private void drawStones(GraphicsContext gc) {
        GameBoard gameBoard = gameController.getGameState().getGameBoard();
        
        for (int row = 0; row < GameBoard.BOARD_SIZE; row++) {
            for (int col = 0; col < GameBoard.BOARD_SIZE; col++) {
                Stone.StoneColor stoneColor = gameBoard.getStoneAt(row, col);
                
                if (stoneColor != Stone.StoneColor.NONE) {
                    double x = BOARD_MARGIN + col * CELL_SIZE;
                    double y = BOARD_MARGIN + row * CELL_SIZE;
                    
                    // Set color based on stone color
                    if (stoneColor == Stone.StoneColor.BLACK) {
                        gc.setFill(Color.BLACK);
                    } else {
                        gc.setFill(Color.WHITE);
                        gc.setStroke(Color.BLACK);
                        gc.setLineWidth(1.0);
                    }
                    
                    // Draw the stone
                    gc.fillOval(x - STONE_RADIUS, y - STONE_RADIUS, STONE_RADIUS * 2, STONE_RADIUS * 2);
                    
                    // Draw outline for white stones
                    if (stoneColor == Stone.StoneColor.WHITE) {
                        gc.strokeOval(x - STONE_RADIUS, y - STONE_RADIUS, STONE_RADIUS * 2, STONE_RADIUS * 2);
                    }
                }
            }
        }
    }
    
    private void handleMouseClick(MouseEvent event) {
        // If the board is not visible in invisible mode, do nothing
        if (gameController.getGameState().getGameMode() == GameState.GameMode.INVISIBLE && 
            !gameController.getGameState().isBoardVisible() && 
            !gameController.getGameState().isGameOver()) {
            
            // Calculate the row and col
            int col = (int) Math.round((event.getX() - BOARD_MARGIN) / CELL_SIZE);
            int row = (int) Math.round((event.getY() - BOARD_MARGIN) / CELL_SIZE);
            
            // Validate bounds
            if (col >= 0 && col < GameBoard.BOARD_SIZE && row >= 0 && row < GameBoard.BOARD_SIZE) {
                gameController.placeStone(row, col);
            }
            
            return;
        }
        
        // Find the nearest intersection
        double minDistance = Double.MAX_VALUE;
        int nearestRow = -1;
        int nearestCol = -1;
        
        for (int row = 0; row < GameBoard.BOARD_SIZE; row++) {
            for (int col = 0; col < GameBoard.BOARD_SIZE; col++) {
                double x = BOARD_MARGIN + col * CELL_SIZE;
                double y = BOARD_MARGIN + row * CELL_SIZE;
                
                double distance = Math.sqrt(Math.pow(event.getX() - x, 2) + Math.pow(event.getY() - y, 2));
                
                if (distance < minDistance) {
                    minDistance = distance;
                    nearestRow = row;
                    nearestCol = col;
                }
            }
        }
        
        // Check if the click is within tolerance of the nearest intersection
        if (minDistance <= CLICK_TOLERANCE) {
            gameController.placeStone(nearestRow, nearestCol);
        }
    }
}