package com.gomoku.model;

import java.io.Serializable;

public class Stone implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum StoneColor {
        BLACK, WHITE, NONE
    }
    
    private final int row;
    private final int col;
    private final StoneColor color;
    
    public Stone(int row, int col, StoneColor color) {
        this.row = row;
        this.col = col;
        this.color = color;
    }
    
    public int getRow() {
        return row;
    }
    
    public int getCol() {
        return col;
    }
    
    public StoneColor getColor() {
        return color;
    }
    
    @Override
    public String toString() {
        return "Stone{" +
                "row=" + row +
                ", col=" + col +
                ", color=" + color +
                '}';
    }
}