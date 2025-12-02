package com.gomoku.strategy;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import com.gomoku.model.Move;
import com.gomoku.model.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for RandomMoveStrategy.
 */
class RandomMoveStrategyTest {
    private RandomMoveStrategy strategy;
    private Board board;
    private Player player;
    
    @BeforeEach
    void setUp() {
        strategy = new RandomMoveStrategy(42L); // Seeded for reproducibility
        board = new Board(10, 10, 5);
        player = new Player("AI", CellState.PLAYER2, true);
    }
    
    @Test
    void testCalculateMove_EmptyBoard() {
        Move move = strategy.calculateMove(board, player);
        
        assertNotNull(move);
        assertTrue(board.isValidPosition(move.getRow(), move.getColumn()));
        assertTrue(board.isEmpty(move.getRow(), move.getColumn()));
    }
    
    @Test
    void testCalculateMove_PartiallyFilledBoard() {
        // Fill some cells
        board.setCell(0, 0, CellState.PLAYER1);
        board.setCell(5, 5, CellState.PLAYER1);
        board.setCell(9, 9, CellState.PLAYER2);
        
        Move move = strategy.calculateMove(board, player);
        
        assertNotNull(move);
        assertTrue(board.isEmpty(move.getRow(), move.getColumn()));
    }
    
    @Test
    void testCalculateMove_FullBoard() {
        // Fill entire board
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                board.setCell(i, j, CellState.PLAYER1);
            }
        }
        
        Move move = strategy.calculateMove(board, player);
        
        assertNull(move);
    }
    
    @Test
    void testCalculateMove_OnlyOneEmptyCell() {
        // Fill all but one cell
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                board.setCell(i, j, CellState.PLAYER1);
            }
        }
        board.setCell(7, 3, CellState.EMPTY);
        
        Move move = strategy.calculateMove(board, player);
        
        assertNotNull(move);
        assertEquals(7, move.getRow());
        assertEquals(3, move.getColumn());
    }
    
    @Test
    void testGetStrategyName() {
        assertEquals("Random Move Strategy", strategy.getStrategyName());
    }
    
    @Test
    void testDeterministicWithSeed() {
        RandomMoveStrategy strategy1 = new RandomMoveStrategy(12345L);
        RandomMoveStrategy strategy2 = new RandomMoveStrategy(12345L);
        
        Board board1 = new Board(10, 10, 5);
        Board board2 = new Board(10, 10, 5);
        
        Move move1 = strategy1.calculateMove(board1, player);
        Move move2 = strategy2.calculateMove(board2, player);
        
        assertEquals(move1, move2);
    }
}
