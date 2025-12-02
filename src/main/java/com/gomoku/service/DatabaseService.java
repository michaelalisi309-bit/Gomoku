package com.gomoku.service;

import com.gomoku.model.Board;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Database service for persisting game boards.
 * This class implements the Singleton pattern to ensure only one database connection
 * is maintained throughout the application lifecycle.
 */
public class DatabaseService {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseService.class);
    
    // Singleton instance
    private static DatabaseService instance;
    
    private static final String DB_URL = "jdbc:h2:./gomoku_db";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    
    private Connection connection;
    private final BoardService boardService;
    
    /**
     * Private constructor for Singleton pattern.
     */
    private DatabaseService() {
        this.boardService = new BoardService();
        initializeDatabase();
    }
    
    /**
     * Gets the singleton instance of DatabaseService.
     * This is the Singleton pattern implementation.
     * 
     * @return the singleton instance
     */
    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
            logger.info("DatabaseService singleton instance created");
        }
        return instance;
    }
    
    /**
     * Initializes the database connection and creates tables if they don't exist.
     */
    private void initializeDatabase() {
        try {
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            logger.info("Database connection established: {}", DB_URL);
            
            createTables();
        } catch (SQLException e) {
            logger.error("Failed to initialize database", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }
    
    /**
     * Creates the necessary database tables.
     * 
     * @throws SQLException if table creation fails
     */
    private void createTables() throws SQLException {
        String createBoardsTable = 
            "CREATE TABLE IF NOT EXISTS boards (" +
            "id INT AUTO_INCREMENT PRIMARY KEY, " +
            "name VARCHAR(255) NOT NULL UNIQUE, " +
            "rows INT NOT NULL, " +
            "columns INT NOT NULL, " +
            "win_condition INT NOT NULL, " +
            "board_state TEXT NOT NULL, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createBoardsTable);
            logger.info("Database tables created/verified");
        }
    }
    
    /**
     * Saves a board to the database.
     * If a board with the same name exists, it will be updated.
     * 
     * @param name the name to save the board under
     * @param board the board to save
     * @return true if save was successful, false otherwise
     */
    public boolean saveBoard(String name, Board board) {
        logger.info("Saving board '{}' to database", name);
        
        String serializedBoard = boardService.serializeBoard(board);
        
        String sql = 
            "MERGE INTO boards (name, rows, columns, win_condition, board_state, updated_at) " +
            "KEY(name) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, board.getRows());
            pstmt.setInt(3, board.getColumns());
            pstmt.setInt(4, board.getWinCondition());
            pstmt.setString(5, serializedBoard);
            pstmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Board '{}' saved successfully", name);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Failed to save board '{}'", name, e);
        }
        
        return false;
    }
    
    /**
     * Loads a board from the database by name.
     * 
     * @param name the name of the board to load
     * @return the loaded board, or null if not found
     */
    public Board loadBoard(String name) {
        logger.info("Loading board '{}' from database", name);
        
        String sql = "SELECT rows, columns, win_condition, board_state FROM boards WHERE name = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int rows = rs.getInt("rows");
                    int columns = rs.getInt("columns");
                    int winCondition = rs.getInt("win_condition");
                    String boardState = rs.getString("board_state");
                    
                    Board board = new Board(rows, columns, winCondition);
                    boardService.deserializeBoard(board, boardState);
                    
                    logger.info("Board '{}' loaded successfully", name);
                    return board;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to load board '{}'", name, e);
        }
        
        logger.warn("Board '{}' not found in database", name);
        return null;
    }
    
    /**
     * Deletes a board from the database.
     * 
     * @param name the name of the board to delete
     * @return true if deletion was successful, false otherwise
     */
    public boolean deleteBoard(String name) {
        logger.info("Deleting board '{}' from database", name);
        
        String sql = "DELETE FROM boards WHERE name = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                logger.info("Board '{}' deleted successfully", name);
                return true;
            }
        } catch (SQLException e) {
            logger.error("Failed to delete board '{}'", name, e);
        }
        
        logger.warn("Board '{}' not found for deletion", name);
        return false;
    }
    
    /**
     * Lists all saved board names.
     * 
     * @return a list of board names
     */
    public List<String> listBoardNames() {
        logger.debug("Listing all board names from database");
        
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM boards ORDER BY updated_at DESC";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
            
            logger.info("Found {} saved boards", names.size());
        } catch (SQLException e) {
            logger.error("Failed to list board names", e);
        }
        
        return names;
    }
    
    /**
     * Checks if a board with the given name exists.
     * 
     * @param name the board name to check
     * @return true if the board exists, false otherwise
     */
    public boolean boardExists(String name) {
        String sql = "SELECT COUNT(*) FROM boards WHERE name = ?";
        
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to check if board exists", e);
        }
        
        return false;
    }
    
    /**
     * Closes the database connection.
     * Should be called when the application is shutting down.
     */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
                logger.info("Database connection closed");
            } catch (SQLException e) {
                logger.error("Error closing database connection", e);
            }
        }
    }
}
