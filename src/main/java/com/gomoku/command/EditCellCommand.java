package com.gomoku.command;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

/**
 * Command to edit a cell on the board.
 * Part of the board editor functionality.
 */
public class EditCellCommand implements Command {
    private static final Logger logger = LoggerFactory.getLogger(EditCellCommand.class);
    private final Board board;
    private final Scanner scanner;
    
    /**
     * Constructs a new EditCellCommand.
     * 
     * @param board the board to edit
     * @param scanner the scanner for user input
     */
    public EditCellCommand(Board board, Scanner scanner) {
        this.board = board;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        System.out.println("\nEdit cell:");
        
        try {
            System.out.print("Row: ");
            int row = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Column: ");
            int col = Integer.parseInt(scanner.nextLine().trim());
            
            if (!board.isValidPosition(row, col)) {
                System.out.println("Invalid position!");
                return;
            }
            
            System.out.println("Enter cell state (X for Player 1, O for Player 2, . for Empty): ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                System.out.println("No input provided!");
                return;
            }
            
            CellState state = CellState.fromChar(input.charAt(0));
            board.setCell(row, col, state);
            
            System.out.println("Cell updated successfully!");
            logger.info("Cell at ({}, {}) set to {}", row, col, state);
            
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numbers for row and column.");
            logger.warn("Invalid edit input", e);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid cell state: " + e.getMessage());
            logger.warn("Invalid cell state input", e);
        }
    }
    
    @Override
    public String getDescription() {
        return "Edit a cell";
    }
}
