package com.gomoku.command;

import com.gomoku.model.Board;
import com.gomoku.service.DatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

/**
 * Command to save the current board to the database.
 */
public class SaveBoardCommand implements Command {
    private static final Logger logger = LoggerFactory.getLogger(SaveBoardCommand.class);
    private final Board board;
    private final Scanner scanner;
    
    /**
     * Constructs a new SaveBoardCommand.
     * 
     * @param board the board to save
     * @param scanner the scanner for user input
     */
    public SaveBoardCommand(Board board, Scanner scanner) {
        this.board = board;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        System.out.print("\nEnter name to save board as: ");
        String name = scanner.nextLine().trim();
        
        if (name.isEmpty()) {
            System.out.println("Board name cannot be empty!");
            return;
        }
        
        DatabaseService dbService = DatabaseService.getInstance();
        
        if (dbService.boardExists(name)) {
            System.out.print("Board '" + name + "' already exists. Overwrite? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (!confirm.equals("y") && !confirm.equals("yes")) {
                System.out.println("Save cancelled.");
                return;
            }
        }
        
        if (dbService.saveBoard(name, board)) {
            System.out.println("Board saved successfully as '" + name + "'!");
        } else {
            System.out.println("Failed to save board.");
        }
    }
    
    @Override
    public String getDescription() {
        return "Save board to database";
    }
}
