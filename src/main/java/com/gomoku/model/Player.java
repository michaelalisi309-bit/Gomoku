package com.gomoku.model;

/**
 * Represents a player in the Gomoku game.
 * Provides information about the player type and associated cell state.
 */
public class Player {
    private final String name;
    private final CellState cellState;
    private final boolean isAI;
    
    /**
     * Constructs a new Player.
     * 
     * @param name the name of the player
     * @param cellState the cell state associated with this player
     * @param isAI true if this player is controlled by AI, false for human
     */
    public Player(String name, CellState cellState, boolean isAI) {
        if (cellState == CellState.EMPTY) {
            throw new IllegalArgumentException("Player cannot be associated with EMPTY cell state");
        }
        this.name = name;
        this.cellState = cellState;
        this.isAI = isAI;
    }
    
    /**
     * Gets the player's name.
     * 
     * @return the player's name
     */
    public String getName() {
        return name;
    }
    
    /**
     * Gets the cell state associated with this player.
     * 
     * @return the cell state (PLAYER1 or PLAYER2)
     */
    public CellState getCellState() {
        return cellState;
    }
    
    /**
     * Checks if this player is controlled by AI.
     * 
     * @return true if AI-controlled, false if human
     */
    public boolean isAI() {
        return isAI;
    }
    
    @Override
    public String toString() {
        return name + " (" + cellState.toChar() + ")" + (isAI ? " [AI]" : "");
    }
}
