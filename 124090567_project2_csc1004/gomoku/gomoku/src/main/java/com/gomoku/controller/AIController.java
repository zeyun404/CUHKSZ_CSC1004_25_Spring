package com.gomoku.controller;

import com.gomoku.model.GameBoard;
import com.gomoku.model.Stone;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AIController {
    private final Random random = new Random();

    /**
     * 计算AI玩家的下一步
     * @param gameBoard 当前游戏板
     * @param aiColor AI玩家的颜色
     * @return 最佳落子位置
     */
    public int[] calculateMove(GameBoard gameBoard, Stone.StoneColor aiColor) {
        Stone.StoneColor opponentColor = (aiColor == Stone.StoneColor.BLACK) ?
                Stone.StoneColor.WHITE : Stone.StoneColor.BLACK;

        // 首先检查防守性移动（阻止对手连成五子）
        int[] defensiveMove = findDefensiveMove(gameBoard, opponentColor, aiColor);
        if (defensiveMove != null) {
            return defensiveMove;
        }

        // 如果没有防守性移动，则寻找进攻性移动（扩展自己的最长线）
        int[] offensiveMove = findOffensiveMove(gameBoard, aiColor);
        if (offensiveMove != null) {
            return offensiveMove;
        }

        // 如果没有找到特定策略移动，选择随机的空位置
        return findRandomMove(gameBoard);
    }

    /**
     * 寻找防守性移动，按照题目要求实现
     * 遍历所有连续的五个格子，如果在中央三个格子中有大于等于两个格子存在人类玩家的棋子
     * 且不存在自己的棋子，同时在边缘两个格子里至少有一个位置不是自己的棋子，
     * 那么在这五个位置里挑选一个空位置下棋
     */
    private int[] findDefensiveMove(GameBoard gameBoard, Stone.StoneColor opponentColor, Stone.StoneColor aiColor) {
        List<int[]> candidateMoves = new ArrayList<>();

        // 检查所有可能的五连位置
        // 水平方向
        for (int row = 0; row < GameBoard.BOARD_SIZE; row++) {
            for (int col = 0; col <= GameBoard.BOARD_SIZE - 5; col++) {
                checkFiveInDirection(gameBoard, row, col, 0, 1, opponentColor, aiColor, candidateMoves);
            }
        }

        // 垂直方向
        for (int row = 0; row <= GameBoard.BOARD_SIZE - 5; row++) {
            for (int col = 0; col < GameBoard.BOARD_SIZE; col++) {
                checkFiveInDirection(gameBoard, row, col, 1, 0, opponentColor, aiColor, candidateMoves);
            }
        }

        // 对角线方向（左上到右下）
        for (int row = 0; row <= GameBoard.BOARD_SIZE - 5; row++) {
            for (int col = 0; col <= GameBoard.BOARD_SIZE - 5; col++) {
                checkFiveInDirection(gameBoard, row, col, 1, 1, opponentColor, aiColor, candidateMoves);
            }
        }

        // 对角线方向（右上到左下）
        for (int row = 0; row <= GameBoard.BOARD_SIZE - 5; row++) {
            for (int col = 4; col < GameBoard.BOARD_SIZE; col++) {
                checkFiveInDirection(gameBoard, row, col, 1, -1, opponentColor, aiColor, candidateMoves);
            }
        }

        if (!candidateMoves.isEmpty()) {
            // 随机选择一个候选移动
            return candidateMoves.get(random.nextInt(candidateMoves.size()));
        }

        return null;
    }

    /**
     * 检查特定方向上的五个连续位置
     */
    private void checkFiveInDirection(GameBoard gameBoard, int startRow, int startCol,
                                      int rowDir, int colDir, Stone.StoneColor opponentColor,
                                      Stone.StoneColor aiColor, List<int[]> candidateMoves) {
        // 中间三个位置
        int opponentStones = 0;
        int aiStones = 0;
        boolean edgeNoAiStone = false;
        List<int[]> emptyPositions = new ArrayList<>();

        // 检查五个位置
        for (int i = 0; i < 5; i++) {
            int row = startRow + i * rowDir;
            int col = startCol + i * colDir;
            Stone.StoneColor color = gameBoard.getStoneAt(row, col);

            // 如果是空位置，记录下来
            if (color == Stone.StoneColor.NONE) {
                emptyPositions.add(new int[]{row, col});
            }

            // 检查中间三个位置
            if (i >= 1 && i <= 3) {
                if (color == opponentColor) {
                    opponentStones++;
                } else if (color == aiColor) {
                    aiStones++;
                }
            }
            // 检查边缘两个位置
            else {
                if (color != aiColor) {
                    edgeNoAiStone = true;
                }
            }
        }

        // 判断是否满足条件：中间三个位置有至少两个对手棋子且没有AI棋子，并且边缘至少有一个位置不是AI棋子
        if (opponentStones >= 2 && aiStones == 0 && edgeNoAiStone && !emptyPositions.isEmpty()) {
            candidateMoves.addAll(emptyPositions);
        }
    }

    /**
     * 寻找进攻性移动，扩展AI的最长线
     */
    private int[] findOffensiveMove(GameBoard gameBoard, Stone.StoneColor aiColor) {
        int maxLength = 0;
        List<int[]> bestMoves = new ArrayList<>();

        // 遍历整个棋盘寻找可以下的位置
        for (int row = 0; row < GameBoard.BOARD_SIZE; row++) {
            for (int col = 0; col < GameBoard.BOARD_SIZE; col++) {
                if (gameBoard.getStoneAt(row, col) == Stone.StoneColor.NONE) {
                    // 模拟在此位置下棋，计算最长连线
                    int length = simulateAndGetMaxLength(gameBoard, row, col, aiColor);

                    if (length > maxLength) {
                        maxLength = length;
                        bestMoves.clear();
                        bestMoves.add(new int[]{row, col});
                    } else if (length == maxLength) {
                        bestMoves.add(new int[]{row, col});
                    }
                }
            }
        }

        if (!bestMoves.isEmpty()) {
            // 随机选择一个最佳移动
            return bestMoves.get(random.nextInt(bestMoves.size()));
        }

        return null;
    }

    /**
     * 模拟在指定位置下棋并获取最长连线长度
     */
    private int simulateAndGetMaxLength(GameBoard gameBoard, int row, int col, Stone.StoneColor aiColor) {
        // 模拟下棋
        gameBoard.placeStone(row, col, aiColor);

        // 获取最长连线
        int maxLength = gameBoard.getLongestRow(aiColor, row, col);

        // 撤销模拟下棋
        gameBoard.removeStone(row, col);

        return maxLength;
    }

    /**
     * 寻找随机移动（当没有找到特定策略移动时）
     */
    private int[] findRandomMove(GameBoard gameBoard) {
        List<int[]> emptyPositions = new ArrayList<>();

        // 收集所有空位置
        for (int row = 0; row < GameBoard.BOARD_SIZE; row++) {
            for (int col = 0; col < GameBoard.BOARD_SIZE; col++) {
                if (gameBoard.getStoneAt(row, col) == Stone.StoneColor.NONE) {
                    emptyPositions.add(new int[]{row, col});
                }
            }
        }

        if (!emptyPositions.isEmpty()) {
            // 随机选择一个空位置
            return emptyPositions.get(random.nextInt(emptyPositions.size()));
        }

        // 棋盘已满
        return null;
    }
}