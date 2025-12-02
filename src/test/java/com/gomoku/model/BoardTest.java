package com.gomoku.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for Board class.
 */
class BoardTest {
    
    @Test
    void testConstructor_ValidDimensions() {
        Board board = new Board(15, 15, 5);
        
        assertEquals(15, board.getRows());
        assertEquals(15, board.getColumns());
        assertEquals(5, board.getWinCondition());
    }
    
    @Test
    void testConstructor_MinimumDimensions() {
        Board board = new Board(3, 3, 3);
        
        assertEquals(3, board.getRows());
        assertEquals(3, board.getColumns());
    }
    
    @Test
    void testConstructor_InvalidRows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Board(2, 10, 5);
        });
    }
    
    @Test
    void testConstructor_InvalidColumns() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Board(10, 2, 5);
        });
    }
    
    @Test
    void testConstructor_InvalidWinCondition() {
        assertThrows(IllegalArgumentException.class, () -> {
            new Board(10, 10, 2);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            new Board(10, 10, 15);
        });
    }
    
    @Test
    void testCopyConstructor() {
        Board original = new Board(10, 10, 5);
        original.setCell(3, 4, CellState.PLAYER1);
        original.setCell(5, 6, CellState.PLAYER2);
        
        Board copy = new Board(original);
        
        assertEquals(original.getRows(), copy.getRows());
        assertEquals(original.getColumns(), copy.getColumns());
        assertEquals(original.getCell(3, 4), copy.getCell(3, 4));
        assertEquals(original.getCell(5, 6), copy.getCell(5, 6));
        
        // Verify deep copy
        copy.setCell(3, 4, CellState.EMPTY);
        assertEquals(CellState.PLAYER1, original.getCell(3, 4));
    }
    
    @Test
    void testInitialState_AllEmpty() {
        Board board = new Board(10, 10, 5);
        
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                assertEquals(CellState.EMPTY, board.getCell(i, j));
            }
        }
    }
    
    @Test
    void testSetCell_Valid() {
        Board board = new Board(10, 10, 5);
        
        board.setCell(5, 5, CellState.PLAYER1);
        assertEquals(CellState.PLAYER1, board.getCell(5, 5));
        
        board.setCell(5, 5, CellState.PLAYER2);
        assertEquals(CellState.PLAYER2, board.getCell(5, 5));
    }
    
    @Test
    void testSetCell_OutOfBounds() {
        Board board = new Board(10, 10, 5);
        
        assertThrows(IndexOutOfBoundsException.class, () -> {
            board.setCell(-1, 5, CellState.PLAYER1);
        });
        
        assertThrows(IndexOutOfBoundsException.class, () -> {
            board.setCell(5, -1, CellState.PLAYER1);
        });
        
        assertThrows(IndexOutOfBoundsException.class, () -> {
            board.setCell(10, 5, CellState.PLAYER1);
        });
    }
    
    @ParameterizedTest
    @CsvSource({
        "0, 0, true",
        "9, 9, true",
        "5, 5, true",
        "-1, 0, false",
        "0, -1, false",
        "10, 0, false",
        "0, 10, false"
    })
    void testIsValidPosition(int row, int col, boolean expected) {
        Board board = new Board(10, 10, 5);
        assertEquals(expected, board.isValidPosition(row, col));
    }
    
    @Test
    void testIsEmpty() {
        Board board = new Board(10, 10, 5);
        
        assertTrue(board.isEmpty(5, 5));
        
        board.setCell(5, 5, CellState.PLAYER1);
        assertFalse(board.isEmpty(5, 5));
    }
    
    @Test
    void testClear() {
        Board board = new Board(10, 10, 5);
        
        board.setCell(0, 0, CellState.PLAYER1);
        board.setCell(5, 5, CellState.PLAYER2);
        board.setCell(9, 9, CellState.PLAYER1);
        
        board.clear();
        
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                assertEquals(CellState.EMPTY, board.getCell(i, j));
            }
        }
    }
    
    @Test
    void testCountEmptyCells() {
        Board board = new Board(5, 5, 3);
        
        assertEquals(25, board.countEmptyCells());
        
        board.setCell(0, 0, CellState.PLAYER1);
        assertEquals(24, board.countEmptyCells());
        
        board.setCell(1, 1, CellState.PLAYER2);
        assertEquals(23, board.countEmptyCells());
    }
    
    @Test
    void testIsFull() {
        Board board = new Board(3, 3, 3);
        
        assertFalse(board.isFull());
        
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board.setCell(i, j, CellState.PLAYER1);
            }
        }
        
        assertTrue(board.isFull());
    }
    
    @Test
    void testToString_ContainsHeaders() {
        Board board = new Board(5, 5, 3);
        String output = board.toString();
        
        assertNotNull(output);
        assertTrue(output.contains("0"));
        assertTrue(output.contains("4"));
    }
}
