package com.gomoku.service;

import com.gomoku.model.*;
import com.gomoku.strategy.RandomMoveStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for GameService.
 * Tests all game logic and business rules.
 */
class GameServiceTest {
    private GameService gameService;
    private BoardService boardService;
    private RandomMoveStrategy aiStrategy;
    
    @BeforeEach
    void setUp() {
        boardService = new BoardService();
        aiStrategy = new RandomMoveStrategy(12345L); // Seeded for reproducibility
        gameService = new GameService(boardService, aiStrategy);
    }
    
    /**
     * Tests creating a new game with default settings.
     */
    @Test
    void testCreateNewGame_Default() {
        GameState game = gameService.createNewGame("Alice", "Bob");
        
        assertNotNull(game);
        assertEquals("Alice", game.getPlayer1().getName());
        assertEquals("Bob", game.getPlayer2().getName());
        assertEquals(15, game.getBoard().getRows());
        assertEquals(15, game.getBoard().getColumns());
        assertEquals(5, game.getBoard().getWinCondition());
        assertEquals(GameState.GameStatus.IN_PROGRESS, game.getStatus());
        assertEquals(game.getPlayer1(), game.getCurrentPlayer());
    }
    
    /**
     * Tests creating a new game with custom settings.
     */
    @Test
    void testCreateNewGame_CustomSize() {
        GameState game = gameService.createNewGame("Player1", "AI", 10, 12, 4);
        
        assertEquals(10, game.getBoard().getRows());
        assertEquals(12, game.getBoard().getColumns());
        assertEquals(4, game.getBoard().getWinCondition());
    }
    
    /**
     * Tests making a valid move.
     */
    @Test
    void testMakeMove_Valid() {
        GameState game = gameService.createNewGame("Alice", "AI");
        Player firstPlayer = game.getCurrentPlayer();
        
        boolean success = gameService.makeMove(game, 5, 5);
        
        assertTrue(success);
        assertEquals(firstPlayer.getCellState(), game.getBoard().getCell(5, 5));
        assertEquals(1, game.getMoveCount());
        assertNotEquals(firstPlayer, game.getCurrentPlayer());
    }
    
    /**
     * Tests making an invalid move (out of bounds).
     */
    @Test
    void testMakeMove_OutOfBounds() {
        GameState game = gameService.createNewGame("Alice", "AI");
        Player firstPlayer = game.getCurrentPlayer();
        
        boolean success = gameService.makeMove(game, 20, 20);
        
        assertFalse(success);
        assertEquals(0, game.getMoveCount());
        assertEquals(firstPlayer, game.getCurrentPlayer());
    }
    
    /**
     * Tests making a move on occupied cell.
     */
    @Test
    void testMakeMove_OccupiedCell() {
        GameState game = gameService.createNewGame("Alice", "AI");
        
        gameService.makeMove(game, 5, 5);
        Player secondPlayer = game.getCurrentPlayer();
        
        boolean success = gameService.makeMove(game, 5, 5);
        
        assertFalse(success);
        assertEquals(1, game.getMoveCount());
        assertEquals(secondPlayer, game.getCurrentPlayer());
    }
    
    /**
     * Tests player switching after valid move.
     */
    @Test
    void testMakeMove_PlayerSwitching() {
        GameState game = gameService.createNewGame("Alice", "AI");
        Player player1 = game.getPlayer1();
        Player player2 = game.getPlayer2();
        
        assertEquals(player1, game.getCurrentPlayer());
        
        gameService.makeMove(game, 0, 0);
        assertEquals(player2, game.getCurrentPlayer());
        
        gameService.makeMove(game, 1, 1);
        assertEquals(player1, game.getCurrentPlayer());
    }
    
    /**
     * Tests winning condition detection.
     */
    @Test
    void testMakeMove_WinDetection() {
        GameState game = gameService.createNewGame("Alice", "AI", 10, 10, 3);
        
        // Player 1 makes winning moves
        gameService.makeMove(game, 5, 5); // Player 1
        gameService.makeMove(game, 0, 0); // AI
        gameService.makeMove(game, 5, 6); // Player 1
        gameService.makeMove(game, 1, 1); // AI
        gameService.makeMove(game, 5, 7); // Player 1 wins
        
        assertEquals(GameState.GameStatus.WON, game.getStatus());
        assertEquals(game.getPlayer1(), game.getWinner());
    }
    
    /**
     * Tests draw detection when board is full.
     */
    @Test
    void testMakeMove_DrawDetection() {
        GameState game = gameService.createNewGame("Alice", "AI", 3, 3, 5);
        Board board = game.getBoard();
        
        // Fill board without winning pattern
        gameService.makeMove(game, 0, 0); // X
        gameService.makeMove(game, 0, 1); // O
        gameService.makeMove(game, 0, 2); // X
        gameService.makeMove(game, 1, 0); // O
        gameService.makeMove(game, 1, 1); // X
        gameService.makeMove(game, 1, 2); // O
        gameService.makeMove(game, 2, 0); // X
        gameService.makeMove(game, 2, 2); // O
        gameService.makeMove(game, 2, 1); // X - board full
        
        assertEquals(GameState.GameStatus.DRAW, game.getStatus());
        assertNull(game.getWinner());
    }
    
    /**
     * Tests that moves cannot be made after game is over.
     */
    @Test
    void testMakeMove_AfterGameOver() {
        GameState game = gameService.createNewGame("Alice", "AI", 10, 10, 3);
        
        // Create winning condition
        gameService.makeMove(game, 5, 5);
        gameService.makeMove(game, 0, 0);
        gameService.makeMove(game, 5, 6);
        gameService.makeMove(game, 1, 1);
        gameService.makeMove(game, 5, 7); // Win
        
        assertTrue(game.isGameOver());
        
        // Try to make another move
        boolean success = gameService.makeMove(game, 2, 2);
        
        assertFalse(success);
    }
    
    /**
     * Tests AI move calculation.
     */
    @Test
    void testMakeAIMove_Success() {
        GameState game = gameService.createNewGame("Human", "AI");
        
        // Make human move first
        gameService.makeMove(game, 5, 5);
        
        // Now it's AI's turn
        assertTrue(game.getCurrentPlayer().isAI());
        
        Move aiMove = gameService.makeAIMove(game);
        
        assertNotNull(aiMove);
        assertTrue(game.getBoard().isValidPosition(aiMove.getRow(), aiMove.getColumn()));
        assertNotEquals(CellState.EMPTY, 
            game.getBoard().getCell(aiMove.getRow(), aiMove.getColumn()));
    }
    
    /**
     * Tests AI move when it's not AI's turn.
     */
    @Test
    void testMakeAIMove_NotAITurn() {
        GameState game = gameService.createNewGame("Human", "AI");
        
        // It's human's turn
        assertFalse(game.getCurrentPlayer().isAI());
        
        Move aiMove = gameService.makeAIMove(game);
        
        assertNull(aiMove);
    }
    
    /**
     * Tests AI move after game is over.
     */
    @Test
    void testMakeAIMove_GameOver() {
        GameState game = gameService.createNewGame("Human", "AI", 5, 5, 3);
        
        // Force game to end
        game.setWinner(game.getPlayer1());
        
        Move aiMove = gameService.makeAIMove(game);
        
        assertNull(aiMove);
    }
    
    /**
     * Tests getting game status string for in-progress game.
     */
    @Test
    void testGetGameStatusString_InProgress() {
        GameState game = gameService.createNewGame("Alice", "AI");
        
        String status = gameService.getGameStatusString(game);
        
        assertTrue(status.contains("Alice"));
        assertTrue(status.contains("turn"));
    }
    
    /**
     * Tests getting game status string for won game.
     */
    @Test
    void testGetGameStatusString_Won() {
        GameState game = gameService.createNewGame("Alice", "AI");
        game.setWinner(game.getPlayer1());
        
        String status = gameService.getGameStatusString(game);
        
        assertTrue(status.contains("Alice"));
        assertTrue(status.contains("wins"));
    }
    
    /**
     * Tests getting game status string for draw.
     */
    @Test
    void testGetGameStatusString_Draw() {
        GameState game = gameService.createNewGame("Alice", "AI");
        game.setDraw();
        
        String status = gameService.getGameStatusString(game);
        
        assertTrue(status.toLowerCase().contains("draw"));
    }
    
    /**
     * Tests board validation for game start.
     */
    @Test
    void testValidateBoardForGame_ValidBoard() {
        Board board = new Board(15, 15, 5);
        
        assertTrue(gameService.validateBoardForGame(board));
    }
    
    /**
     * Tests board validation when board is full.
     */
    @Test
    void testValidateBoardForGame_FullBoard() {
        Board board = new Board(3, 3, 3);
        
        // Fill entire board
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board.setCell(i, j, CellState.PLAYER1);
            }
        }
        
        assertFalse(gameService.validateBoardForGame(board));
    }
    
    /**
     * Tests board validation when too many stones are placed.
     */
    @Test
    void testValidateBoardForGame_TooManyStones() {
        Board board = new Board(10, 10, 5);
        
        // Fill more than 20% of board
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 3; j++) {
                board.setCell(i, j, CellState.PLAYER1);
            }
        }
        
        assertFalse(gameService.validateBoardForGame(board));
    }
    
    /**
     * Tests complete game flow.
     */
    @Test
    void testCompleteGameFlow() {
        GameState game = gameService.createNewGame("Alice", "AI", 8, 8, 4);
        
        int moveCount = 0;
        int maxMoves = 64; // Prevent infinite loop
        
        while (!game.isGameOver() && moveCount < maxMoves) {
            if (game.getCurrentPlayer().isAI()) {
                Move move = gameService.makeAIMove(game);
                assertNotNull(move);
            } else {
                // Simulate human move
                boolean moved = false;
                for (int i = 0; i < 8 && !moved; i++) {
                    for (int j = 0; j < 8 && !moved; j++) {
                        if (game.getBoard().isEmpty(i, j)) {
                            gameService.makeMove(game, i, j);
                            moved = true;
                        }
                    }
                }
            }
            moveCount++;
        }
        
        assertTrue(game.isGameOver() || moveCount >= maxMoves);
    }
}
