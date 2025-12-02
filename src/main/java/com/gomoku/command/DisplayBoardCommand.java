package com.gomoku.command;

import com.gomoku.model.Board;

/**
 * Command to display the current board.
 */
public class DisplayBoardCommand implements Command {
    private final Board board;
    
    /**
     * Constructs a new DisplayBoardCommand.
     * 
     * @param board the board to display
     */
    public DisplayBoardCommand(Board board) {
        this.board = board;
    }
    
    @Override
    public void execute() {
        System.out.println("\n" + board.toString());
    }
    
    @Override
    public String getDescription() {
        return "Display board";
    }
}
