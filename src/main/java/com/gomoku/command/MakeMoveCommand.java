package com.gomoku.command;

import com.gomoku.model.Board;
import com.gomoku.model.GameState;
import com.gomoku.service.GameService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

/**
 * Command to make a move in the game.
 * Implements the Command pattern.
 */
public class MakeMoveCommand implements Command {
    private static final Logger logger = LoggerFactory.getLogger(MakeMoveCommand.class);
    private final GameState gameState;
    private final GameService gameService;
    private final Scanner scanner;
    
    /**
     * Constructs a new MakeMoveCommand.
     * 
     * @param gameState the current game state
     * @param gameService the game service
     * @param scanner the scanner for user input
     */
    public MakeMoveCommand(GameState gameState, GameService gameService, Scanner scanner) {
        this.gameState = gameState;
        this.gameService = gameService;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        if (gameState.isGameOver()) {
            System.out.println("Game is already over!");
            return;
        }
        
        if (gameState.getCurrentPlayer().isAI()) {
            System.out.println("It's the AI's turn. Cannot make manual move.");
            return;
        }
        
        Board board = gameState.getBoard();
        System.out.println("\nEnter your move:");
        
        try {
            System.out.print("Row: ");
            int row = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Column: ");
            int col = Integer.parseInt(scanner.nextLine().trim());
            
            if (gameService.makeMove(gameState, row, col)) {
                System.out.println("Move made successfully!");
            } else {
                System.out.println("Invalid move. Please try again.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numbers only.");
            logger.warn("Invalid move input", e);
        }
    }
    
    @Override
    public String getDescription() {
        return "Make a move";
    }
}
