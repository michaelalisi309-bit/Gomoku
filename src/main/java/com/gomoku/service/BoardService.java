package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Service class for board-related operations.
 * Contains business logic for board manipulation and win condition checking.
 */
public class BoardService {
    private static final Logger logger = LoggerFactory.getLogger(BoardService.class);
    
    /**
     * Checks if there is a winner at the specified position.
     * This checks all four directions: horizontal, vertical, and both diagonals.
     * 
     * @param board the game board
     * @param row the row of the last move
     * @param col the column of the last move
     * @return true if the move at (row, col) creates a winning line, false otherwise
     */
    public boolean checkWin(Board board, int row, int col) {
        CellState player = board.getCell(row, col);
        
        if (player == CellState.EMPTY) {
            return false;
        }
        
        logger.debug("Checking win condition at position ({}, {}) for player {}", 
            row, col, player);
        
        // Check all four directions
        boolean horizontal = checkDirection(board, row, col, 0, 1, player);
        boolean vertical = checkDirection(board, row, col, 1, 0, player);
        boolean diagonal1 = checkDirection(board, row, col, 1, 1, player);
        boolean diagonal2 = checkDirection(board, row, col, 1, -1, player);
        
        boolean hasWon = horizontal || vertical || diagonal1 || diagonal2;
        
        if (hasWon) {
            logger.info("Win condition met at position ({}, {}) for player {}", 
                row, col, player);
        }
        
        return hasWon;
    }
    
    /**
     * Checks if there are enough consecutive stones in a specific direction.
     * 
     * @param board the game board
     * @param row the starting row
     * @param col the starting column
     * @param deltaRow the row direction (-1, 0, or 1)
     * @param deltaCol the column direction (-1, 0, or 1)
     * @param player the player to check for
     * @return true if win condition is met in this direction, false otherwise
     */
    private boolean checkDirection(Board board, int row, int col, 
                                   int deltaRow, int deltaCol, CellState player) {
        int count = 1; // Count the current stone
        
        // Check in positive direction
        count += countConsecutive(board, row, col, deltaRow, deltaCol, player);
        
        // Check in negative direction
        count += countConsecutive(board, row, col, -deltaRow, -deltaCol, player);
        
        return count >= board.getWinCondition();
    }
    
    /**
     * Counts consecutive stones of the same player in a given direction.
     * 
     * @param board the game board
     * @param row the starting row
     * @param col the starting column
     * @param deltaRow the row direction
     * @param deltaCol the column direction
     * @param player the player to check for
     * @return the number of consecutive stones found
     */
    private int countConsecutive(Board board, int row, int col, 
                                 int deltaRow, int deltaCol, CellState player) {
        int count = 0;
        int currentRow = row + deltaRow;
        int currentCol = col + deltaCol;
        
        while (board.isValidPosition(currentRow, currentCol) &&
               board.getCell(currentRow, currentCol) == player) {
            count++;
            currentRow += deltaRow;
            currentCol += deltaCol;
        }
        
        return count;
    }
    
    /**
     * Validates if a move is legal on the board.
     * 
     * @param board the game board
     * @param row the row of the move
     * @param col the column of the move
     * @return true if the move is valid, false otherwise
     */
    public boolean isValidMove(Board board, int row, int col) {
        if (!board.isValidPosition(row, col)) {
            logger.warn("Invalid move: position ({}, {}) is out of bounds", row, col);
            return false;
        }
        
        if (!board.isEmpty(row, col)) {
            logger.warn("Invalid move: position ({}, {}) is already occupied", row, col);
            return false;
        }
        
        return true;
    }
    
    /**
     * Creates a string representation of the board for saving/loading.
     * 
     * @param board the game board
     * @return a string representation of the board state
     */
    public String serializeBoard(Board board) {
        StringBuilder sb = new StringBuilder();
        
        for (int i = 0; i < board.getRows(); i++) {
            for (int j = 0; j < board.getColumns(); j++) {
                sb.append(board.getCell(i, j).toChar());
            }
            if (i < board.getRows() - 1) {
                sb.append('\n');
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Restores a board from its string representation.
     * 
     * @param board the board to restore to
     * @param serialized the serialized board state
     * @throws IllegalArgumentException if the serialized data is invalid
     */
    public void deserializeBoard(Board board, String serialized) {
        String[] lines = serialized.split("\n");
        
        if (lines.length != board.getRows()) {
            throw new IllegalArgumentException(
                "Serialized board has wrong number of rows: expected " + 
                board.getRows() + ", got " + lines.length);
        }
        
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].length() != board.getColumns()) {
                throw new IllegalArgumentException(
                    "Row " + i + " has wrong number of columns: expected " + 
                    board.getColumns() + ", got " + lines[i].length());
            }
            
            for (int j = 0; j < lines[i].length(); j++) {
                CellState state = CellState.fromChar(lines[i].charAt(j));
                board.setCell(i, j, state);
            }
        }
        
        logger.info("Board deserialized successfully");
    }
}
