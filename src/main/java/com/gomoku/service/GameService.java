package com.gomoku.service;

import com.gomoku.model.*;
import com.gomoku.model.GameState.GameStatus;
import com.gomoku.strategy.MoveStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for game-related operations.
 * Contains the core business logic for playing Gomoku.
 */
public class GameService {
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);
    private final BoardService boardService;
    private final MoveStrategy aiStrategy;
    
    /**
     * Constructs a new GameService.
     * 
     * @param boardService the board service for board operations
     * @param aiStrategy the strategy for AI move calculation
     */
    public GameService(BoardService boardService, MoveStrategy aiStrategy) {
        this.boardService = boardService;
        this.aiStrategy = aiStrategy;
    }
    
    /**
     * Creates a new game with default settings (15x15 board, win condition of 5).
     * 
     * @param player1Name the name of the first player
     * @param player2Name the name of the second player (AI)
     * @return a new GameState
     */
    public GameState createNewGame(String player1Name, String player2Name) {
        return createNewGame(player1Name, player2Name, 15, 15, 5);
    }
    
    /**
     * Creates a new game with custom settings.
     * 
     * @param player1Name the name of the first player
     * @param player2Name the name of the second player (AI)
     * @param rows the number of rows
     * @param columns the number of columns
     * @param winCondition the number of consecutive stones needed to win
     * @return a new GameState
     */
    public GameState createNewGame(String player1Name, String player2Name, 
                                  int rows, int columns, int winCondition) {
        logger.info("Creating new game: {}x{} board, win condition: {}", 
            rows, columns, winCondition);
        
        Board board = new Board(rows, columns, winCondition);
        Player player1 = new Player(player1Name, CellState.PLAYER1, false);
        Player player2 = new Player(player2Name, CellState.PLAYER2, true);
        
        GameState gameState = new GameState(board, player1, player2);
        
        logger.info("Game created: {} vs {}", player1, player2);
        return gameState;
    }
    
    /**
     * Makes a move for the current player.
     * 
     * @param gameState the current game state
     * @param row the row of the move
     * @param col the column of the move
     * @return true if the move was successful, false otherwise
     */
    public boolean makeMove(GameState gameState, int row, int col) {
        if (gameState.isGameOver()) {
            logger.warn("Cannot make move: game is already over");
            return false;
        }
        
        Board board = gameState.getBoard();
        
        if (!boardService.isValidMove(board, row, col)) {
            return false;
        }
        
        Player currentPlayer = gameState.getCurrentPlayer();
        board.setCell(row, col, currentPlayer.getCellState());
        gameState.incrementMoveCount();
        
        logger.info("Move made: {} placed stone at ({}, {})", 
            currentPlayer.getName(), row, col);
        
        // Check for win
        if (boardService.checkWin(board, row, col)) {
            gameState.setWinner(currentPlayer);
            logger.info("Game over: {} wins!", currentPlayer.getName());
            return true;
        }
        
        // Check for draw
        if (board.isFull()) {
            gameState.setDraw();
            logger.info("Game over: Draw!");
            return true;
        }
        
        // Switch to next player
        gameState.switchPlayer();
        
        return true;
    }
    
    /**
     * Makes a move for the AI player.
     * 
     * @param gameState the current game state
     * @return the move made by the AI, or null if no move could be made
     */
    public Move makeAIMove(GameState gameState) {
        if (gameState.isGameOver()) {
            logger.warn("Cannot make AI move: game is already over");
            return null;
        }
        
        Player currentPlayer = gameState.getCurrentPlayer();
        
        if (!currentPlayer.isAI()) {
            logger.warn("Cannot make AI move: current player is not AI");
            return null;
        }
        
        logger.info("AI ({}) is calculating move...", aiStrategy.getStrategyName());
        
        Move move = aiStrategy.calculateMove(gameState.getBoard(), currentPlayer);
        
        if (move == null) {
            logger.error("AI failed to calculate a valid move");
            return null;
        }
        
        makeMove(gameState, move.getRow(), move.getColumn());
        
        return move;
    }
    
    /**
     * Gets the current game status as a string.
     * 
     * @param gameState the game state
     * @return a descriptive string of the game status
     */
    public String getGameStatusString(GameState gameState) {
        GameStatus status = gameState.getStatus();
        
        switch (status) {
            case WON:
                return gameState.getWinner().getName() + " wins!";
            case DRAW:
                return "Game ended in a draw!";
            case IN_PROGRESS:
            default:
                return gameState.getCurrentPlayer().getName() + "'s turn";
        }
    }
    
    /**
     * Validates the board configuration for starting a game.
     * 
     * @param board the board to validate
     * @return true if the board is valid for starting a game
     */
    public boolean validateBoardForGame(Board board) {
        // Check if board has reasonable number of stones already placed
        int totalCells = board.getRows() * board.getColumns();
        int emptyCells = board.countEmptyCells();
        
        if (emptyCells == 0) {
            logger.warn("Board validation failed: board is full");
            return false;
        }
        
        // Board should be mostly empty to start a fair game
        if (emptyCells < totalCells * 0.8) {
            logger.warn("Board validation failed: too many stones already placed");
            return false;
        }
        
        logger.info("Board validated successfully");
        return true;
    }
}
