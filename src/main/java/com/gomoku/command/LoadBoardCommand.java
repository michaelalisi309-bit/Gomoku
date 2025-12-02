package com.gomoku.command;

import com.gomoku.model.Board;
import com.gomoku.service.DatabaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Scanner;

/**
 * Command to load a board from the database.
 */
public class LoadBoardCommand implements Command {
    private static final Logger logger = LoggerFactory.getLogger(LoadBoardCommand.class);
    private final Board[] boardReference;
    private final Scanner scanner;
    
    /**
     * Constructs a new LoadBoardCommand.
     * 
     * @param boardReference array reference to store the loaded board
     * @param scanner the scanner for user input
     */
    public LoadBoardCommand(Board[] boardReference, Scanner scanner) {
        this.boardReference = boardReference;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        DatabaseService dbService = DatabaseService.getInstance();
        List<String> savedBoards = dbService.listBoardNames();
        
        if (savedBoards.isEmpty()) {
            System.out.println("\nNo saved boards found.");
            return;
        }
        
        System.out.println("\nSaved boards:");
        for (int i = 0; i < savedBoards.size(); i++) {
            System.out.println((i + 1) + ". " + savedBoards.get(i));
        }
        
        System.out.print("\nEnter board name to load: ");
        String name = scanner.nextLine().trim();
        
        Board loadedBoard = dbService.loadBoard(name);
        
        if (loadedBoard != null) {
            boardReference[0] = loadedBoard;
            System.out.println("Board '" + name + "' loaded successfully!");
            System.out.println(loadedBoard);
        } else {
            System.out.println("Failed to load board '" + name + "'.");
        }
    }
    
    @Override
    public String getDescription() {
        return "Load board from database";
    }
}
