package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for BoardService.
 * Tests all business logic related to board operations.
 */
class BoardServiceTest {
    private BoardService boardService;
    private Board board;
    
    @BeforeEach
    void setUp() {
        boardService = new BoardService();
        board = new Board(15, 15, 5);
    }
    
    /**
     * Tests horizontal win detection.
     */
    @Test
    void testCheckWin_Horizontal() {
        // Place 5 horizontal stones
        for (int col = 0; col < 5; col++) {
            board.setCell(7, col, CellState.PLAYER1);
        }
        
        // Check win at different positions
        assertTrue(boardService.checkWin(board, 7, 2));
        assertTrue(boardService.checkWin(board, 7, 0));
        assertTrue(boardService.checkWin(board, 7, 4));
    }
    
    /**
     * Tests vertical win detection.
     */
    @Test
    void testCheckWin_Vertical() {
        // Place 5 vertical stones
        for (int row = 5; row < 10; row++) {
            board.setCell(row, 7, CellState.PLAYER2);
        }
        
        assertTrue(boardService.checkWin(board, 7, 7));
        assertTrue(boardService.checkWin(board, 5, 7));
        assertTrue(boardService.checkWin(board, 9, 7));
    }
    
    /**
     * Tests diagonal (top-left to bottom-right) win detection.
     */
    @Test
    void testCheckWin_DiagonalDownRight() {
        // Place 5 diagonal stones
        for (int i = 0; i < 5; i++) {
            board.setCell(i, i, CellState.PLAYER1);
        }
        
        assertTrue(boardService.checkWin(board, 2, 2));
        assertTrue(boardService.checkWin(board, 0, 0));
        assertTrue(boardService.checkWin(board, 4, 4));
    }
    
    /**
     * Tests diagonal (bottom-left to top-right) win detection.
     */
    @Test
    void testCheckWin_DiagonalUpRight() {
        // Place 5 diagonal stones (going up-right)
        for (int i = 0; i < 5; i++) {
            board.setCell(10 - i, i, CellState.PLAYER2);
        }
        
        assertTrue(boardService.checkWin(board, 8, 2));
        assertTrue(boardService.checkWin(board, 10, 0));
        assertTrue(boardService.checkWin(board, 6, 4));
    }
    
    /**
     * Tests that 4 consecutive stones don't win.
     */
    @Test
    void testCheckWin_FourInRow_NoWin() {
        // Place only 4 stones
        for (int col = 0; col < 4; col++) {
            board.setCell(5, col, CellState.PLAYER1);
        }
        
        assertFalse(boardService.checkWin(board, 5, 2));
    }
    
    /**
     * Tests win detection with interruption.
     */
    @Test
    void testCheckWin_Interrupted_NoWin() {
        // Place stones with gap
        board.setCell(5, 0, CellState.PLAYER1);
        board.setCell(5, 1, CellState.PLAYER1);
        board.setCell(5, 2, CellState.PLAYER2); // Interruption
        board.setCell(5, 3, CellState.PLAYER1);
        board.setCell(5, 4, CellState.PLAYER1);
        
        assertFalse(boardService.checkWin(board, 5, 1));
        assertFalse(boardService.checkWin(board, 5, 4));
    }
    
    /**
     * Tests win detection on empty cell.
     */
    @Test
    void testCheckWin_EmptyCell() {
        assertFalse(boardService.checkWin(board, 5, 5));
    }
    
    /**
     * Tests validation of valid moves.
     */
    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "7, 7",
        "14, 14",
        "0, 14",
        "14, 0"
    })
    void testIsValidMove_ValidPositions(int row, int col) {
        assertTrue(boardService.isValidMove(board, row, col));
    }
    
    /**
     * Tests validation of invalid positions.
     */
    @ParameterizedTest
    @CsvSource({
        "-1, 0",
        "0, -1",
        "15, 0",
        "0, 15",
        "100, 100"
    })
    void testIsValidMove_OutOfBounds(int row, int col) {
        assertFalse(boardService.isValidMove(board, row, col));
    }
    
    /**
     * Tests validation of occupied cells.
     */
    @Test
    void testIsValidMove_OccupiedCell() {
        board.setCell(5, 5, CellState.PLAYER1);
        assertFalse(boardService.isValidMove(board, 5, 5));
    }
    
    /**
     * Tests board serialization.
     */
    @Test
    void testSerializeBoard() {
        // Create a simple pattern
        board.setCell(0, 0, CellState.PLAYER1);
        board.setCell(0, 1, CellState.PLAYER2);
        board.setCell(1, 0, CellState.PLAYER2);
        
        String serialized = boardService.serializeBoard(board);
        
        assertNotNull(serialized);
        assertTrue(serialized.startsWith("XO"));
        assertTrue(serialized.contains("\n"));
        
        // Count lines
        String[] lines = serialized.split("\n");
        assertEquals(15, lines.length);
        
        // Check each line has correct length
        for (String line : lines) {
            assertEquals(15, line.length());
        }
    }
    
    /**
     * Tests board deserialization.
     */
    @Test
    void testDeserializeBoard() {
        // Serialize a board
        board.setCell(0, 0, CellState.PLAYER1);
        board.setCell(2, 3, CellState.PLAYER2);
        board.setCell(5, 7, CellState.PLAYER1);
        
        String serialized = boardService.serializeBoard(board);
        
        // Create new board and deserialize
        Board newBoard = new Board(15, 15, 5);
        boardService.deserializeBoard(newBoard, serialized);
        
        // Verify cells match
        assertEquals(CellState.PLAYER1, newBoard.getCell(0, 0));
        assertEquals(CellState.PLAYER2, newBoard.getCell(2, 3));
        assertEquals(CellState.PLAYER1, newBoard.getCell(5, 7));
        assertEquals(CellState.EMPTY, newBoard.getCell(1, 1));
    }
    
    /**
     * Tests deserialization with wrong number of rows.
     */
    @Test
    void testDeserializeBoard_WrongRows() {
        String invalidData = "XXX\nOOO"; // Only 2 rows
        
        assertThrows(IllegalArgumentException.class, () -> {
            boardService.deserializeBoard(board, invalidData);
        });
    }
    
    /**
     * Tests deserialization with wrong number of columns.
     */
    @Test
    void testDeserializeBoard_WrongColumns() {
        StringBuilder invalidData = new StringBuilder();
        for (int i = 0; i < 15; i++) {
            invalidData.append("XXX\n"); // Only 3 columns
        }
        
        assertThrows(IllegalArgumentException.class, () -> {
            boardService.deserializeBoard(board, invalidData.toString().trim());
        });
    }
    
    /**
     * Tests serialize-deserialize round trip.
     */
    @Test
    void testSerializeDeserialize_RoundTrip() {
        // Create complex pattern
        for (int i = 0; i < 5; i++) {
            board.setCell(i, i, CellState.PLAYER1);
            board.setCell(i, 14 - i, CellState.PLAYER2);
        }
        
        String serialized = boardService.serializeBoard(board);
        Board newBoard = new Board(15, 15, 5);
        boardService.deserializeBoard(newBoard, serialized);
        
        // Verify all cells match
        for (int i = 0; i < 15; i++) {
            for (int j = 0; j < 15; j++) {
                assertEquals(board.getCell(i, j), newBoard.getCell(i, j),
                    "Mismatch at (" + i + ", " + j + ")");
            }
        }
    }
    
    /**
     * Tests win detection on smaller board.
     */
    @Test
    void testCheckWin_SmallerBoard() {
        Board smallBoard = new Board(5, 5, 3);
        BoardService service = new BoardService();
        
        // Place 3 in a row
        smallBoard.setCell(0, 0, CellState.PLAYER1);
        smallBoard.setCell(0, 1, CellState.PLAYER1);
        smallBoard.setCell(0, 2, CellState.PLAYER1);
        
        assertTrue(service.checkWin(smallBoard, 0, 1));
    }
    
    /**
     * Tests edge case: win at board boundary.
     */
    @Test
    void testCheckWin_AtBoundary() {
        // Horizontal at right edge
        for (int col = 10; col < 15; col++) {
            board.setCell(7, col, CellState.PLAYER1);
        }
        
        assertTrue(boardService.checkWin(board, 7, 14));
        assertTrue(boardService.checkWin(board, 7, 10));
    }
}
