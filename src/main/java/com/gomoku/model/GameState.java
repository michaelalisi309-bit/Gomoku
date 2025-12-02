package com.gomoku.model;

/**
 * Represents the current state of a Gomoku game.
 * Tracks the board, players, current turn, and game status.
 */
public class GameState {
    private final Board board;
    private final Player player1;
    private final Player player2;
    private Player currentPlayer;
    private GameStatus status;
    private Player winner;
    private int moveCount;
    
    /**
     * Represents the possible states of the game.
     */
    public enum GameStatus {
        /** Game is in progress */
        IN_PROGRESS,
        
        /** Game ended with a winner */
        WON,
        
        /** Game ended in a draw (board full, no winner) */
        DRAW
    }
    
    /**
     * Constructs a new GameState with the specified board and players.
     * 
     * @param board the game board
     * @param player1 the first player
     * @param player2 the second player
     */
    public GameState(Board board, Player player1, Player player2) {
        if (player1.getCellState() == player2.getCellState()) {
            throw new IllegalArgumentException("Players must have different cell states");
        }
        
        this.board = board;
        this.player1 = player1;
        this.player2 = player2;
        this.currentPlayer = player1;
        this.status = GameStatus.IN_PROGRESS;
        this.winner = null;
        this.moveCount = 0;
    }
    
    /**
     * Gets the game board.
     * 
     * @return the board
     */
    public Board getBoard() {
        return board;
    }
    
    /**
     * Gets the first player.
     * 
     * @return player 1
     */
    public Player getPlayer1() {
        return player1;
    }
    
    /**
     * Gets the second player.
     * 
     * @return player 2
     */
    public Player getPlayer2() {
        return player2;
    }
    
    /**
     * Gets the current player whose turn it is.
     * 
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }
    
    /**
     * Gets the current game status.
     * 
     * @return the game status
     */
    public GameStatus getStatus() {
        return status;
    }
    
    /**
     * Gets the winner of the game.
     * 
     * @return the winning player, or null if the game is not won
     */
    public Player getWinner() {
        return winner;
    }
    
    /**
     * Gets the total number of moves made in the game.
     * 
     * @return the move count
     */
    public int getMoveCount() {
        return moveCount;
    }
    
    /**
     * Switches to the next player's turn.
     */
    public void switchPlayer() {
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }
    
    /**
     * Sets the game status to WON with the specified winner.
     * 
     * @param winner the winning player
     */
    public void setWinner(Player winner) {
        this.status = GameStatus.WON;
        this.winner = winner;
    }
    
    /**
     * Sets the game status to DRAW.
     */
    public void setDraw() {
        this.status = GameStatus.DRAW;
        this.winner = null;
    }
    
    /**
     * Increments the move count.
     */
    public void incrementMoveCount() {
        this.moveCount++;
    }
    
    /**
     * Checks if the game is over (won or draw).
     * 
     * @return true if the game is over, false otherwise
     */
    public boolean isGameOver() {
        return status != GameStatus.IN_PROGRESS;
    }
    
    /**
     * Gets the opponent of the specified player.
     * 
     * @param player the player
     * @return the opponent
     */
    public Player getOpponent(Player player) {
        return (player == player1) ? player2 : player1;
    }
}
