package com.gomoku.controller;

import com.gomoku.model.Player;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class TimerController {
    private static final long UPDATE_INTERVAL = 100; // Update every 100ms
    
    private GameController gameController;
    private Timeline timeline;
    private long lastUpdateTime;
    
    public TimerController(GameController gameController) {
        this.gameController = gameController;
        this.timeline = new Timeline(
            new KeyFrame(Duration.millis(UPDATE_INTERVAL), e -> updateTimer())
        );
        timeline.setCycleCount(Animation.INDEFINITE);
    }
    
    public void startTimer() {
        lastUpdateTime = System.currentTimeMillis();
        timeline.play();
    }
    
    public void stopTimer() {
        timeline.stop();
    }
    
    public void resetTimer() {
        stopTimer();
        startTimer();
    }
    
    private void updateTimer() {
        // Skip if game is over
        if (gameController.getGameState().isGameOver()) {
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - lastUpdateTime;
        lastUpdateTime = currentTime;
        
        Player currentPlayer = gameController.getGameState().getCurrentPlayer();
        currentPlayer.decreaseTimeLeft(elapsed);
        
        // Update the view
        gameController.updateViews();
        
        // Check if time expired
        if (currentPlayer.getTimeLeft() <= 0) {
            gameController.timeExpired();
        }
    }
}