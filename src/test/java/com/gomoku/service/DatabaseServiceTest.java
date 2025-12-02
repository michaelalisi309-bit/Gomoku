package com.gomoku.service;

import com.gomoku.model.Board;
import com.gomoku.model.CellState;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive test suite for DatabaseService.
 * Tests database operations and singleton pattern.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DatabaseServiceTest {
    private static DatabaseService dbService;
    private static final String TEST_BOARD_NAME = "test_board_";
    private static int testCounter = 0;
    
    @BeforeAll
    static void setUpClass() {
        dbService = DatabaseService.getInstance();
    }
    
    @BeforeEach
    void setUp() {
        testCounter++;
    }
    
    @AfterEach
    void tearDown() {
        // Clean up test boards
        String boardName = TEST_BOARD_NAME + testCounter;
        if (dbService.boardExists(boardName)) {
            dbService.deleteBoard(boardName);
        }
    }
    
    /**
     * Tests singleton pattern - getInstance always returns same instance.
     */
    @Test
    @Order(1)
    void testSingleton_SameInstance() {
        DatabaseService instance1 = DatabaseService.getInstance();
        DatabaseService instance2 = DatabaseService.getInstance();
        
        assertSame(instance1, instance2);
    }
    
    /**
     * Tests saving a new board.
     */
    @Test
    @Order(2)
    void testSaveBoard_NewBoard() {
        Board board = new Board(10, 10, 5);
        board.setCell(0, 0, CellState.PLAYER1);
        board.setCell(1, 1, CellState.PLAYER2);
        
        String boardName = TEST_BOARD_NAME + testCounter;
        boolean success = dbService.saveBoard(boardName, board);
        
        assertTrue(success);
        assertTrue(dbService.boardExists(boardName));
    }
    
    /**
     * Tests updating an existing board.
     */
    @Test
    @Order(3)
    void testSaveBoard_UpdateExisting() {
        String boardName = TEST_BOARD_NAME + testCounter;
        
        // Save initial board
        Board board1 = new Board(8, 8, 5);
        board1.setCell(0, 0, CellState.PLAYER1);
        dbService.saveBoard(boardName, board1);
        
        // Update with different configuration
        Board board2 = new Board(8, 8, 5);
        board2.setCell(0, 0, CellState.PLAYER2);
        board2.setCell(1, 1, CellState.PLAYER1);
        boolean success = dbService.saveBoard(boardName, board2);
        
        assertTrue(success);
        
        // Verify updated board
        Board loaded = dbService.loadBoard(boardName);
        assertEquals(CellState.PLAYER2, loaded.getCell(0, 0));
        assertEquals(CellState.PLAYER1, loaded.getCell(1, 1));
    }
    
    /**
     * Tests loading an existing board.
     */
    @Test
    @Order(4)
    void testLoadBoard_Success() {
        String boardName = TEST_BOARD_NAME + testCounter;
        
        // Create and save board
        Board original = new Board(12, 12, 5);
        original.setCell(5, 5, CellState.PLAYER1);
        original.setCell(6, 6, CellState.PLAYER2);
        dbService.saveBoard(boardName, original);
        
        // Load board
        Board loaded = dbService.loadBoard(boardName);
        
        assertNotNull(loaded);
        assertEquals(12, loaded.getRows());
        assertEquals(12, loaded.getColumns());
        assertEquals(5, loaded.getWinCondition());
        assertEquals(CellState.PLAYER1, loaded.getCell(5, 5));
        assertEquals(CellState.PLAYER2, loaded.getCell(6, 6));
    }
    
    /**
     * Tests loading a non-existent board.
     */
    @Test
    @Order(5)
    void testLoadBoard_NotFound() {
        Board loaded = dbService.loadBoard("non_existent_board_xyz");
        
        assertNull(loaded);
    }
    
    /**
     * Tests deleting an existing board.
     */
    @Test
    @Order(6)
    void testDeleteBoard_Success() {
        String boardName = TEST_BOARD_NAME + testCounter;
        
        // Save board
        Board board = new Board(10, 10, 5);
        dbService.saveBoard(boardName, board);
        assertTrue(dbService.boardExists(boardName));
        
        // Delete board
        boolean success = dbService.deleteBoard(boardName);
        
        assertTrue(success);
        assertFalse(dbService.boardExists(boardName));
    }
    
    /**
     * Tests deleting a non-existent board.
     */
    @Test
    @Order(7)
    void testDeleteBoard_NotFound() {
        boolean success = dbService.deleteBoard("non_existent_board_xyz");
        
        assertFalse(success);
    }
    
    /**
     * Tests checking if a board exists.
     */
    @Test
    @Order(8)
    void testBoardExists() {
        String boardName = TEST_BOARD_NAME + testCounter;
        
        assertFalse(dbService.boardExists(boardName));
        
        Board board = new Board(10, 10, 5);
        dbService.saveBoard(boardName, board);
        
        assertTrue(dbService.boardExists(boardName));
    }
    
    /**
     * Tests listing all board names.
     */
    @Test
    @Order(9)
    void testListBoardNames() {
        // Save multiple boards
        String name1 = TEST_BOARD_NAME + testCounter + "_1";
        String name2 = TEST_BOARD_NAME + testCounter + "_2";
        String name3 = TEST_BOARD_NAME + testCounter + "_3";
        
        Board board = new Board(10, 10, 5);
        dbService.saveBoard(name1, board);
        dbService.saveBoard(name2, board);
        dbService.saveBoard(name3, board);
        
        List<String> names = dbService.listBoardNames();
        
        assertNotNull(names);
        assertTrue(names.contains(name1));
        assertTrue(names.contains(name2));
        assertTrue(names.contains(name3));
        
        // Cleanup
        dbService.deleteBoard(name1);
        dbService.deleteBoard(name2);
        dbService.deleteBoard(name3);
    }
    
    /**
     * Tests listing when no boards exist.
     */
    @Test
    @Order(10)
    void testListBoardNames_Empty() {
        // Clean up all test boards first
        List<String> allBoards = dbService.listBoardNames();
        for (String name : allBoards) {
            if (name.startsWith(TEST_BOARD_NAME)) {
                dbService.deleteBoard(name);
            }
        }
        
        List<String> names = dbService.listBoardNames();
        
        // Should return empty list, not null
        assertNotNull(names);
    }
    
    /**
     * Tests saving and loading complex board patterns.
     */
    @Test
    @Order(11)
    void testSaveLoadBoard_ComplexPattern() {
        String boardName = TEST_BOARD_NAME + testCounter;
        
        // Create board with complex pattern
        Board original = new Board(15, 15, 5);
        
        // Diagonal pattern
        for (int i = 0; i < 5; i++) {
            original.setCell(i, i, CellState.PLAYER1);
            original.setCell(i, 14 - i, CellState.PLAYER2);
        }
        
        // Horizontal pattern
        for (int j = 5; j < 10; j++) {
            original.setCell(7, j, CellState.PLAYER1);
        }
        
        dbService.saveBoard(boardName, original);
        Board loaded = dbService.loadBoard(boardName);
        
        // Verify all patterns match
        for (int i = 0; i < 15; i++) {
            for (int j = 0; j < 15; j++) {
                assertEquals(original.getCell(i, j), loaded.getCell(i, j),
                    "Mismatch at (" + i + ", " + j + ")");
            }
        }
    }
    
    /**
     * Tests saving boards with different dimensions.
     */
    @Test
    @Order(12)
    void testSaveLoadBoard_DifferentDimensions() {
        String name1 = TEST_BOARD_NAME + testCounter + "_small";
        String name2 = TEST_BOARD_NAME + testCounter + "_large";
        
        Board smallBoard = new Board(5, 5, 3);
        smallBoard.setCell(2, 2, CellState.PLAYER1);
        
        Board largeBoard = new Board(20, 20, 5);
        largeBoard.setCell(10, 10, CellState.PLAYER2);
        
        dbService.saveBoard(name1, smallBoard);
        dbService.saveBoard(name2, largeBoard);
        
        Board loadedSmall = dbService.loadBoard(name1);
        Board loadedLarge = dbService.loadBoard(name2);
        
        assertEquals(5, loadedSmall.getRows());
        assertEquals(20, loadedLarge.getRows());
        assertEquals(CellState.PLAYER1, loadedSmall.getCell(2, 2));
        assertEquals(CellState.PLAYER2, loadedLarge.getCell(10, 10));
        
        // Cleanup
        dbService.deleteBoard(name1);
        dbService.deleteBoard(name2);
    }
}
