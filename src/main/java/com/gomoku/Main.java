package com.gomoku;

import com.gomoku.command.*;
import com.gomoku.model.*;
import com.gomoku.service.BoardService;
import com.gomoku.service.DatabaseService;
import com.gomoku.service.GameService;
import com.gomoku.strategy.RandomMoveStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Scanner;

/**
 * Main entry point for the Gomoku game application.
 * Provides a command-line interface for playing the game and editing boards.
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);
    
    /**
     * Main method - entry point of the application.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        logger.info("Gomoku application started");
        
        System.out.println("=================================");
        System.out.println("   Welcome to Gomoku (Five in a Row)");
        System.out.println("=================================\n");
        
        try {
            showMainMenu();
        } finally {
            DatabaseService.getInstance().close();
            scanner.close();
            logger.info("Gomoku application shutdown");
        }
    }
    
    /**
     * Displays the main menu and handles user selection.
     */
    private static void showMainMenu() {
        while (true) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Play Game");
            System.out.println("2. Board Editor");
            System.out.println("3. Exit");
            System.out.print("\nSelect an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    playGame();
                    break;
                case "2":
                    boardEditor();
                    break;
                case "3":
                    System.out.println("\nThank you for playing Gomoku!");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
    
    /**
     * Starts and manages a game session.
     */
    private static void playGame() {
        logger.info("Starting new game session");
        
        // Get game configuration
        System.out.println("\n--- NEW GAME SETUP ---");
        System.out.print("Enter your name: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Player";
        }
        
        System.out.print("Board rows (default 15): ");
        String rowsInput = scanner.nextLine().trim();
        int rows = rowsInput.isEmpty() ? 15 : Integer.parseInt(rowsInput);
        
        System.out.print("Board columns (default 15): ");
        String colsInput = scanner.nextLine().trim();
        int cols = colsInput.isEmpty() ? 15 : Integer.parseInt(colsInput);
        
        System.out.print("Win condition (default 5): ");
        String winInput = scanner.nextLine().trim();
        int winCondition = winInput.isEmpty() ? 5 : Integer.parseInt(winInput);
        
        // Initialize services
        BoardService boardService = new BoardService();
        RandomMoveStrategy aiStrategy = new RandomMoveStrategy();
        GameService gameService = new GameService(boardService, aiStrategy);
        
        // Create game
        GameState gameState = gameService.createNewGame(playerName, "AI", rows, cols, winCondition);
        
        System.out.println("\nGame started!");
        System.out.println(gameState.getPlayer1() + " vs " + gameState.getPlayer2());
        System.out.println(gameState.getBoard());
        
        // Game loop
        while (!gameState.isGameOver()) {
            System.out.println("\n" + gameService.getGameStatusString(gameState));
            
            if (gameState.getCurrentPlayer().isAI()) {
                System.out.println("\nAI is thinking...");
                Move aiMove = gameService.makeAIMove(gameState);
                if (aiMove != null) {
                    System.out.println("AI played at " + aiMove);
                }
            } else {
                System.out.println("\n--- YOUR TURN ---");
                System.out.println("1. Make a move");
                System.out.println("2. Show board");
                System.out.println("3. Save board");
                System.out.println("4. Quit game");
                System.out.print("\nSelect an option: ");
                
                String choice = scanner.nextLine().trim();
                
                switch (choice) {
                    case "1":
                        new MakeMoveCommand(gameState, gameService, scanner).execute();
                        break;
                    case "2":
                        new DisplayBoardCommand(gameState.getBoard()).execute();
                        break;
                    case "3":
                        new SaveBoardCommand(gameState.getBoard(), scanner).execute();
                        break;
                    case "4":
                        System.out.println("Quitting game...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                        continue;
                }
            }
            
            if (!gameState.isGameOver()) {
                System.out.println(gameState.getBoard());
            }
        }
        
        // Game over
        System.out.println("\n=== GAME OVER ===");
        System.out.println(gameState.getBoard());
        System.out.println(gameService.getGameStatusString(gameState));
        System.out.println("Total moves: " + gameState.getMoveCount());
        
        logger.info("Game session ended: {}", gameService.getGameStatusString(gameState));
    }
    
    /**
     * Starts and manages the board editor.
     */
    private static void boardEditor() {
        logger.info("Starting board editor");
        
        System.out.println("\n--- BOARD EDITOR ---");
        System.out.println("1. Create new board");
        System.out.println("2. Load existing board");
        System.out.print("\nSelect an option: ");
        
        String choice = scanner.nextLine().trim();
        
        Board[] currentBoard = new Board[1];
        
        switch (choice) {
            case "1":
                currentBoard[0] = createNewBoard();
                break;
            case "2":
                new LoadBoardCommand(currentBoard, scanner).execute();
                break;
            default:
                System.out.println("Invalid option.");
                return;
        }
        
        if (currentBoard[0] == null) {
            System.out.println("No board to edit.");
            return;
        }
        
        editBoard(currentBoard[0]);
    }
    
    /**
     * Creates a new empty board with user-specified dimensions.
     * 
     * @return the newly created board
     */
    private static Board createNewBoard() {
        try {
            System.out.print("Board rows: ");
            int rows = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Board columns: ");
            int cols = Integer.parseInt(scanner.nextLine().trim());
            
            System.out.print("Win condition: ");
            int winCondition = Integer.parseInt(scanner.nextLine().trim());
            
            Board board = new Board(rows, cols, winCondition);
            System.out.println("\nNew board created!");
            System.out.println(board);
            
            return board;
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Using default 15x15 board.");
            return new Board(15, 15, 5);
        }
    }
    
    /**
     * Provides an interactive editor for modifying a board.
     * 
     * @param board the board to edit
     */
    private static void editBoard(Board board) {
        while (true) {
            System.out.println("\n--- BOARD EDITOR MENU ---");
            System.out.println("1. Display board");
            System.out.println("2. Edit cell");
            System.out.println("3. Clear board");
            System.out.println("4. Save board");
            System.out.println("5. Load board");
            System.out.println("6. Back to main menu");
            System.out.print("\nSelect an option: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    new DisplayBoardCommand(board).execute();
                    break;
                case "2":
                    new EditCellCommand(board, scanner).execute();
                    System.out.println(board);
                    break;
                case "3":
                    board.clear();
                    System.out.println("Board cleared!");
                    System.out.println(board);
                    break;
                case "4":
                    new SaveBoardCommand(board, scanner).execute();
                    break;
                case "5":
                    Board[] loadedBoard = new Board[1];
                    new LoadBoardCommand(loadedBoard, scanner).execute();
                    if (loadedBoard[0] != null) {
                        // Copy loaded board to current board
                        for (int i = 0; i < board.getRows() && i < loadedBoard[0].getRows(); i++) {
                            for (int j = 0; j < board.getColumns() && j < loadedBoard[0].getColumns(); j++) {
                                board.setCell(i, j, loadedBoard[0].getCell(i, j));
                            }
                        }
                    }
                    break;
                case "6":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }
}
