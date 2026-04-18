package com.gomoku.util;

import com.gomoku.model.GameState;

import java.io.*;

public class GameSerializer {
    
    /**
     * Saves the current game state to a file.
     * 
     * @param gameState The game state to save
     * @param file The file to save to
     * @return True if save was successful, false otherwise
     */
    public static boolean saveGame(GameState gameState, File file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(gameState);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Loads a game state from a file.
     * 
     * @param file The file to load from
     * @return The loaded game state, or null if loading failed
     */
    public static GameState loadGame(File file) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (GameState) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}