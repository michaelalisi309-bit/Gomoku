package com.gomoku.strategy;

import com.gomoku.model.Board;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A simple AI strategy that randomly selects a valid move from all available positions.
 * This is a concrete implementation of the Strategy pattern.
 */
public class RandomMoveStrategy implements MoveStrategy {
    private static final Logger logger = LoggerFactory.getLogger(RandomMoveStrategy.class);
    private final Random random;
    
    /**
     * Constructs a new RandomMoveStrategy with a default random number generator.
     */
    public RandomMoveStrategy() {
        this.random = new Random();
    }
    
    /**
     * Constructs a new RandomMoveStrategy with a seeded random number generator.
     * Useful for testing to ensure reproducible results.
     * 
     * @param seed the seed for the random number generator
     */
    public RandomMoveStrategy(long seed) {
        this.random = new Random(seed);
    }
    
    /**
     * Calculates a random move from all available empty cells.
     * 
     * @param board the current game board
     * @param player the player for whom to calculate the move
     * @return a randomly selected move, or null if no moves are available
     */
    @Override
    public Move calculateMove(Board board, Player player) {
        logger.debug("Calculating random move for player: {}", player.getName());
        
        List<Move> availableMoves = getAvailableMoves(board);
        
        if (availableMoves.isEmpty()) {
            logger.warn("No available moves on the board");
            return null;
        }
        
        Move selectedMove = availableMoves.get(random.nextInt(availableMoves.size()));
        logger.info("AI selected move: {} from {} available moves", 
            selectedMove, availableMoves.size());
        
        return selectedMove;
    }
    
    /**
     * Gets all available (empty) positions on the board.
     * 
     * @param board the game board
     * @return a list of all valid moves
     */
    private List<Move> getAvailableMoves(Board board) {
        List<Move> moves = new ArrayList<>();
        
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getColumns(); col++) {
                if (board.isEmpty(row, col)) {
                    moves.add(new Move(row, col));
                }
            }
        }
        
        return moves;
    }
    
    @Override
    public String getStrategyName() {
        return "Random Move Strategy";
    }
}
