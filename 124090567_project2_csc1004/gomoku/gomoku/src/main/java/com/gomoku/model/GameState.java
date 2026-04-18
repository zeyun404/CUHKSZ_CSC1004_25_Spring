package com.gomoku.model;

import java.io.Serializable;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum GameMode {
        NORMAL, INVISIBLE, AI
    }
    
    private Player blackPlayer;
    private Player whitePlayer;
    private Player currentPlayer;
    private GameBoard gameBoard;
    private boolean gameOver;
    private Player winner;
    private GameMode gameMode;
    private boolean boardVisible;
    private boolean blackIsAI;
    private boolean whiteIsAI;
    
    public GameState() {
        blackPlayer = new Player(Stone.StoneColor.BLACK);
        whitePlayer = new Player(Stone.StoneColor.WHITE);
        currentPlayer = blackPlayer; // Black starts first
        gameBoard = new GameBoard();
        gameOver = false;
        winner = null;
        gameMode = GameMode.NORMAL; // Default mode
        boardVisible = true;
        blackIsAI = false;
        whiteIsAI = false;
    }
    
    public Player getBlackPlayer() {
        return blackPlayer;
    }
    
    public Player getWhitePlayer() {
        return whitePlayer;
    }
    
    public Player getCurrentPlayer() {
        return currentPlayer;
    }
    
    public GameBoard getGameBoard() {
        return gameBoard;
    }
    
    public boolean isGameOver() {
        return gameOver;
    }
    
    public Player getWinner() {
        return winner;
    }
    
    public GameMode getGameMode() {
        return gameMode;
    }
    
    public void setGameMode(GameMode gameMode) {
        this.gameMode = gameMode;
        
        // If switching to invisible mode, hide the board
        if (gameMode == GameMode.INVISIBLE) {
            boardVisible = false;
        } else {
            boardVisible = true;
        }
    }
    
    public boolean isBoardVisible() {
        return boardVisible;
    }
    
    public void setBoardVisible(boolean visible) {
        this.boardVisible = visible;
    }
    
    public boolean isBlackAI() {
        return blackIsAI;
    }

    public void setBlackIsAI(boolean blackIsAI) {
        this.blackIsAI = blackIsAI;
    }

    public boolean isWhiteAI() {
        return whiteIsAI;
    }

    public void setWhiteIsAI(boolean whiteIsAI) {
        this.whiteIsAI = whiteIsAI;
    }

    public boolean isCurrentPlayerAI() {
        return (currentPlayer == blackPlayer && blackIsAI) || 
               (currentPlayer == whitePlayer && whiteIsAI);
    }
    
    public void switchPlayer() {
        currentPlayer = (currentPlayer == blackPlayer) ? whitePlayer : blackPlayer;
        
        // Reset current player's timer
        currentPlayer.resetTimer();
        
        // In invisible mode, hide the board on player switch
        if (gameMode == GameMode.INVISIBLE) {
            boardVisible = false;
        }
    }
    
    public void setGameOver(Player winner) {
        this.gameOver = true;
        this.winner = winner;
        this.boardVisible = true; // Always show board when game is over
    }
    
    public void reset() {
        gameBoard.reset();
        blackPlayer = new Player(Stone.StoneColor.BLACK);
        whitePlayer = new Player(Stone.StoneColor.WHITE);
        currentPlayer = blackPlayer;
        gameOver = false;
        winner = null;
        boardVisible = gameMode != GameMode.INVISIBLE;
        // AI 设置保持不变
    }
}