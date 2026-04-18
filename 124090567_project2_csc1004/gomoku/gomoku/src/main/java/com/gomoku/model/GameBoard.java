package com.gomoku.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GameBoard implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final int BOARD_SIZE = 20;
    public static final int WIN_COUNT = 5;

    private Stone.StoneColor[][] board;
    private List<Stone> moveHistory;

    public GameBoard() {
        board = new Stone.StoneColor[BOARD_SIZE][BOARD_SIZE];
        moveHistory = new ArrayList<>();

        // Initialize board with NONE
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                board[row][col] = Stone.StoneColor.NONE;
            }
        }
    }

    public boolean placeStone(int row, int col, Stone.StoneColor color) {
        // Check if the position is valid
        if (!isValidPosition(row, col)) {
            return false;
        }

        // Check if the position is empty
        if (board[row][col] != Stone.StoneColor.NONE) {
            return false;
        }

        // Place the stone
        board[row][col] = color;
        moveHistory.add(new Stone(row, col, color));

        return true;
    }

    // 新添加的 removeStone 方法 - 确保它在类定义内部
    public void removeStone(int row, int col) {
        // 检查位置是否有效
        if (!isValidPosition(row, col)) {
            return;
        }

        // 移除棋子
        board[row][col] = Stone.StoneColor.NONE;

        // 如果需要，移除这一步棋的历史记录
        moveHistory.removeIf(stone -> stone.getRow() == row && stone.getCol() == col);
    }

    public boolean isValidPosition(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    public Stone.StoneColor getStoneAt(int row, int col) {
        if (!isValidPosition(row, col)) {
            return Stone.StoneColor.NONE;
        }
        return board[row][col];
    }

    public List<Stone> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    public int getLongestRow(Stone.StoneColor color, int row, int col) {
        int maxLength = 0;

        // Check horizontal
        maxLength = Math.max(maxLength, countDirection(row, col, 0, 1, color) +
                countDirection(row, col, 0, -1, color) - 1);

        // Check vertical
        maxLength = Math.max(maxLength, countDirection(row, col, 1, 0, color) +
                countDirection(row, col, -1, 0, color) - 1);

        // Check diagonal (top-left to bottom-right)
        maxLength = Math.max(maxLength, countDirection(row, col, 1, 1, color) +
                countDirection(row, col, -1, -1, color) - 1);

        // Check diagonal (top-right to bottom-left)
        maxLength = Math.max(maxLength, countDirection(row, col, 1, -1, color) +
                countDirection(row, col, -1, 1, color) - 1);

        return maxLength;
    }

    private int countDirection(int row, int col, int rowDelta, int colDelta, Stone.StoneColor color) {
        int count = 0;

        while (isValidPosition(row, col) && getStoneAt(row, col) == color) {
            count++;
            row += rowDelta;
            col += colDelta;
        }

        return count;
    }

    public boolean checkWin(int row, int col, Stone.StoneColor color) {
        return getLongestRow(color, row, col) >= WIN_COUNT;
    }

    public void reset() {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                board[row][col] = Stone.StoneColor.NONE;
            }
        }
        moveHistory.clear();
    }
}