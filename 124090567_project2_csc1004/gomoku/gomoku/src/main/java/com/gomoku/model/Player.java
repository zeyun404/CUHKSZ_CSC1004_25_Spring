package com.gomoku.model;

import java.io.Serializable;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final Stone.StoneColor color;
    private int moveCount;
    private int maxRowLength;
    private int viewChancesLeft;
    private int invalidMovesLeft;
    private long timeLeft;
    
    public Player(Stone.StoneColor color) {
        this.color = color;
        this.moveCount = 0;
        this.maxRowLength = 0;
        this.viewChancesLeft = 3; // Default 3 view chances for invisible mode
        this.invalidMovesLeft = 3; // Default 3 invalid moves allowed
        this.timeLeft = 30 * 1000; // Default 30 seconds per move
    }
    
    public Stone.StoneColor getColor() {
        return color;
    }
    
    public int getMoveCount() {
        return moveCount;
    }
    
    public void incrementMoveCount() {
        moveCount++;
    }
    
    public int getMaxRowLength() {
        return maxRowLength;
    }
    
    public void updateMaxRowLength(int length) {
        if (length > maxRowLength) {
            maxRowLength = length;
        }
    }
    
    public int getViewChancesLeft() {
        return viewChancesLeft;
    }
    
    public boolean useViewChance() {
        if (viewChancesLeft > 0) {
            viewChancesLeft--;
            return true;
        }
        return false;
    }
    
    public int getInvalidMovesLeft() {
        return invalidMovesLeft;
    }
    
    public boolean useInvalidMove() {
        if (invalidMovesLeft > 0) {
            invalidMovesLeft--;
            return true;
        }
        return false;
    }
    
    public void resetInvalidMoves() {
        invalidMovesLeft = 3;
    }
    
    public long getTimeLeft() {
        return timeLeft;
    }
    
    public void setTimeLeft(long timeLeft) {
        this.timeLeft = timeLeft;
    }
    
    public void decreaseTimeLeft(long milliseconds) {
        timeLeft -= milliseconds;
        if (timeLeft < 0) {
            timeLeft = 0;
        }
    }
    
    public void resetTimer() {
        timeLeft = 30 * 1000; // Reset to 30 seconds
    }
}