package com.gomoku.model;

import java.util.Arrays;

/**
 * Represents a Gomoku game board.
 * The board is a rectangular grid of NxM cells where players can place their stones.
 * This class follows the Builder pattern for flexible board creation.
 */
public class Board {
    private final int rows;
    private final int columns;
    private final CellState[][] cells;
    private final int winCondition;
    
    /**
     * Constructs a new Board with the specified dimensions.
     * 
     * @param rows the number of rows (N)
     * @param columns the number of columns (M)
     * @param winCondition the number of consecutive stones needed to win (typically 5)
     */
    public Board(int rows, int columns, int winCondition) {
        if (rows < 3 || columns < 3) {
            throw new IllegalArgumentException("Board must be at least 3x3");
        }
        if (winCondition < 3 || winCondition > Math.max(rows, columns)) {
            throw new IllegalArgumentException("Win condition must be between 3 and max(rows, columns)");
        }
        
        this.rows = rows;
        this.columns = columns;
        this.winCondition = winCondition;
        this.cells = new CellState[rows][columns];
        
        // Initialize all cells to EMPTY
        for (int i = 0; i < rows; i++) {
            Arrays.fill(cells[i], CellState.EMPTY);
        }
    }
    
    /**
     * Creates a deep copy of another board.
     * 
     * @param other the board to copy
     */
    public Board(Board other) {
        this.rows = other.rows;
        this.columns = other.columns;
        this.winCondition = other.winCondition;
        this.cells = new CellState[rows][columns];
        
        for (int i = 0; i < rows; i++) {
            System.arraycopy(other.cells[i], 0, this.cells[i], 0, columns);
        }
    }
    
    /**
     * Gets the number of rows in the board.
     * 
     * @return the number of rows
     */
    public int getRows() {
        return rows;
    }
    
    /**
     * Gets the number of columns in the board.
     * 
     * @return the number of columns
     */
    public int getColumns() {
        return columns;
    }
    
    /**
     * Gets the win condition (number of consecutive stones needed to win).
     * 
     * @return the win condition
     */
    public int getWinCondition() {
        return winCondition;
    }
    
    /**
     * Gets the state of a cell at the specified position.
     * 
     * @param row the row index (0-based)
     * @param column the column index (0-based)
     * @return the state of the cell
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    public CellState getCell(int row, int column) {
        validatePosition(row, column);
        return cells[row][column];
    }
    
    /**
     * Sets the state of a cell at the specified position.
     * 
     * @param row the row index (0-based)
     * @param column the column index (0-based)
     * @param state the new state for the cell
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    public void setCell(int row, int column, CellState state) {
        validatePosition(row, column);
        cells[row][column] = state;
    }
    
    /**
     * Checks if a position is valid on the board.
     * 
     * @param row the row index
     * @param column the column index
     * @return true if the position is valid, false otherwise
     */
    public boolean isValidPosition(int row, int column) {
        return row >= 0 && row < rows && column >= 0 && column < columns;
    }
    
    /**
     * Checks if a cell is empty at the specified position.
     * 
     * @param row the row index
     * @param column the column index
     * @return true if the cell is empty, false otherwise
     */
    public boolean isEmpty(int row, int column) {
        return isValidPosition(row, column) && cells[row][column] == CellState.EMPTY;
    }
    
    /**
     * Clears the entire board, setting all cells to EMPTY.
     */
    public void clear() {
        for (int i = 0; i < rows; i++) {
            Arrays.fill(cells[i], CellState.EMPTY);
        }
    }
    
    /**
     * Counts the number of empty cells on the board.
     * 
     * @return the number of empty cells
     */
    public int countEmptyCells() {
        int count = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < columns; j++) {
                if (cells[i][j] == CellState.EMPTY) {
                    count++;
                }
            }
        }
        return count;
    }
    
    /**
     * Checks if the board is full (no empty cells).
     * 
     * @return true if the board is full, false otherwise
     */
    public boolean isFull() {
        return countEmptyCells() == 0;
    }
    
    /**
     * Validates that a position is within board boundaries.
     * 
     * @param row the row index
     * @param column the column index
     * @throws IndexOutOfBoundsException if the position is invalid
     */
    private void validatePosition(int row, int column) {
        if (!isValidPosition(row, column)) {
            throw new IndexOutOfBoundsException(
                String.format("Invalid position: (%d, %d). Board size: %dx%d", 
                    row, column, rows, columns));
        }
    }
    
    /**
     * Returns a string representation of the board.
     * 
     * @return a visual representation of the board
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        
        // Column headers
        sb.append("   ");
        for (int j = 0; j < columns; j++) {
            sb.append(String.format("%2d ", j));
        }
        sb.append("\n");
        
        // Board rows
        for (int i = 0; i < rows; i++) {
            sb.append(String.format("%2d ", i));
            for (int j = 0; j < columns; j++) {
                sb.append(" ").append(cells[i][j].toChar()).append(" ");
            }
            sb.append("\n");
        }
        
        return sb.toString();
    }
}
