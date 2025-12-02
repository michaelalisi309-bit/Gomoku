package com.gomoku.model;

/**
 * Represents a move in the Gomoku game.
 * Encapsulates the position where a player wants to place their stone.
 */
public class Move {
    private final int row;
    private final int column;
    
    /**
     * Constructs a new Move.
     * 
     * @param row the row index (0-based)
     * @param column the column index (0-based)
     */
    public Move(int row, int column) {
        this.row = row;
        this.column = column;
    }
    
    /**
     * Gets the row index of this move.
     * 
     * @return the row index
     */
    public int getRow() {
        return row;
    }
    
    /**
     * Gets the column index of this move.
     * 
     * @return the column index
     */
    public int getColumn() {
        return column;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Move move = (Move) o;
        return row == move.row && column == move.column;
    }
    
    @Override
    public int hashCode() {
        return 31 * row + column;
    }
    
    @Override
    public String toString() {
        return "(" + row + ", " + column + ")";
    }
}
