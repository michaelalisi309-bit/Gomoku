package com.gomoku.strategy;

import com.gomoku.model.Board;
import com.gomoku.model.Move;
import com.gomoku.model.Player;

/**
 * Strategy interface for AI move selection.
 * This is the Strategy pattern - different AI implementations can be created
 * by implementing this interface with different algorithms.
 */
public interface MoveStrategy {
    /**
     * Calculates the best move for the given player on the current board.
     * 
     * @param board the current game board
     * @param player the player for whom to calculate the move
     * @return the selected move, or null if no move is available
     */
    Move calculateMove(Board board, Player player);
    
    /**
     * Gets the name of this strategy.
     * 
     * @return the strategy name
     */
    String getStrategyName();
}
