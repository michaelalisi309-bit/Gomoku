package com.gomoku.model;

/**
 * Represents the possible states of a cell on the Gomoku board.
 * Each cell can be empty or occupied by one of the two players.
 */
public enum CellState {
    /** Empty cell - no player has placed a stone here */
    EMPTY,
    
    /** Cell occupied by Player 1 (usually represented as 'X' or Black) */
    PLAYER1,
    
    /** Cell occupied by Player 2 (usually represented as 'O' or White, or AI) */
    PLAYER2;
    
    /**
     * Returns a character representation of the cell state.
     * 
     * @return '.' for EMPTY, 'X' for PLAYER1, 'O' for PLAYER2
     */
    public char toChar() {
        switch (this) {
            case PLAYER1:
                return 'X';
            case PLAYER2:
                return 'O';
            default:
                return '.';
        }
    }
    
    /**
     * Converts a character to its corresponding CellState.
     * 
     * @param c the character to convert
     * @return the corresponding CellState
     * @throws IllegalArgumentException if the character is not valid
     */
    public static CellState fromChar(char c) {
        switch (c) {
            case 'X':
            case 'x':
                return PLAYER1;
            case 'O':
            case 'o':
                return PLAYER2;
            case '.':
            case ' ':
                return EMPTY;
            default:
                throw new IllegalArgumentException("Invalid cell character: " + c);
        }
    }
}
