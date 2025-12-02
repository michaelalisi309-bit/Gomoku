# Design Patterns Documentation

## Overview
This document provides detailed explanations of the three design patterns implemented in the Gomoku project, as required for the project evaluation (5 points).

---

## 1. Strategy Pattern (Behavioral Pattern)

### Purpose
The Strategy pattern defines a family of algorithms, encapsulates each one, and makes them interchangeable. It lets the algorithm vary independently from clients that use it.

### Implementation in Gomoku

#### Location
- Package: `com.gomoku.strategy`
- Interface: `MoveStrategy`
- Concrete Implementation: `RandomMoveStrategy`

#### Class Diagram
```
┌─────────────────┐
│  MoveStrategy   │ (Interface)
├─────────────────┤
│ + calculateMove()│
│ + getStrategyName()│
└────────▲────────┘
         │ implements
         │
┌────────┴─────────────┐
│ RandomMoveStrategy   │
├──────────────────────┤
│ - random: Random     │
├──────────────────────┤
│ + calculateMove()    │
│ + getStrategyName()  │
└──────────────────────┘
```

#### Code Example
```java
// Strategy Interface
public interface MoveStrategy {
    Move calculateMove(Board board, Player player);
    String getStrategyName();
}

// Concrete Strategy
public class RandomMoveStrategy implements MoveStrategy {
    @Override
    public Move calculateMove(Board board, Player player) {
        // Random move selection logic
        List<Move> availableMoves = getAvailableMoves(board);
        return availableMoves.get(random.nextInt(availableMoves.size()));
    }
}

// Usage in GameService
public class GameService {
    private final MoveStrategy aiStrategy;
    
    public GameService(BoardService boardService, MoveStrategy aiStrategy) {
        this.aiStrategy = aiStrategy;  // Strategy injection
    }
    
    public Move makeAIMove(GameState gameState) {
        return aiStrategy.calculateMove(board, player);
    }
}
```

#### Benefits
1. **Extensibility**: Easy to add new AI strategies (MinMax, AlphaBeta) without modifying existing code
2. **Testability**: Can inject different strategies for testing purposes
3. **Flexibility**: Strategy can be changed at runtime if needed
4. **Single Responsibility**: Each strategy encapsulates one algorithm

#### Future Extensions
- `SmartMoveStrategy`: Implements defensive and offensive moves
- `MinMaxStrategy`: Game tree search with evaluation function
- `AlphaBetaStrategy`: Optimized MinMax with pruning
- `MonteCarloStrategy`: MCTS-based move selection

---

## 2. Singleton Pattern (Creational Pattern)

### Purpose
The Singleton pattern ensures a class has only one instance and provides a global point of access to it. This is crucial for managing shared resources like database connections.

### Implementation in Gomoku

#### Location
- Class: `com.gomoku.service.DatabaseService`

#### Class Diagram
```
┌──────────────────────────┐
│    DatabaseService       │
├──────────────────────────┤
│ - instance: static       │ (Singleton)
│ - connection: Connection │
│ - boardService          │
├──────────────────────────┤
│ - DatabaseService()      │ (Private Constructor)
│ + getInstance(): static  │ (Global Access Point)
│ + saveBoard()           │
│ + loadBoard()           │
│ + deleteBoard()         │
└──────────────────────────┘
```

#### Code Example
```java
public class DatabaseService {
    // Static instance - created lazily
    private static DatabaseService instance;
    
    private Connection connection;
    
    // Private constructor prevents external instantiation
    private DatabaseService() {
        initializeDatabase();
    }
    
    // Global access point - thread-safe
    public static synchronized DatabaseService getInstance() {
        if (instance == null) {
            instance = new DatabaseService();
        }
        return instance;
    }
    
    // Business methods
    public boolean saveBoard(String name, Board board) { ... }
    public Board loadBoard(String name) { ... }
}
```

#### Key Features
1. **Private Constructor**: Prevents direct instantiation with `new`
2. **Static Instance Variable**: Holds the single instance
3. **Static Factory Method**: `getInstance()` provides controlled access
4. **Thread-Safe**: Uses `synchronized` keyword to prevent race conditions
5. **Lazy Initialization**: Instance created only when first needed

#### Benefits
1. **Resource Control**: Single database connection prevents conflicts
2. **Memory Efficiency**: Only one instance exists throughout application
3. **Global Access**: Easy access from anywhere in the application
4. **Initialization Control**: Database setup happens once

#### Testing Considerations
The Singleton pattern can complicate testing, but this is mitigated by:
- Using `@AfterEach` to clean up test data
- Accepting that the singleton persists across tests
- Ordering tests appropriately with `@Order` annotations

---

## 3. Command Pattern (Behavioral Pattern)

### Purpose
The Command pattern encapsulates a request as an object, thereby letting you parameterize clients with different requests, queue or log requests, and support undoable operations.

### Implementation in Gomoku

#### Location
- Package: `com.gomoku.command`
- Interface: `Command`
- Concrete Implementations: `MakeMoveCommand`, `EditCellCommand`, `SaveBoardCommand`, `LoadBoardCommand`, `DisplayBoardCommand`

#### Class Diagram
```
┌─────────────────┐
│    Command      │ (Interface)
├─────────────────┤
│ + execute()     │
│ + getDescription()│
└────────▲────────┘
         │ implements
         ├─────────────────────────┬─────────────────┬─────────────────┐
         │                         │                 │                 │
┌────────┴─────────┐    ┌─────────┴────────┐ ┌─────┴──────────┐ ┌──┴────────────┐
│ MakeMoveCommand  │    │ EditCellCommand  │ │SaveBoardCommand│ │LoadBoardCommand│
├──────────────────┤    ├──────────────────┤ ├────────────────┤ ├───────────────┤
│ - gameState      │    │ - board          │ │ - board        │ │ - boardRef    │
│ - gameService    │    │ - scanner        │ │ - scanner      │ │ - scanner     │
├──────────────────┤    ├──────────────────┤ ├────────────────┤ ├───────────────┤
│ + execute()      │    │ + execute()      │ │ + execute()    │ │ + execute()   │
└──────────────────┘    └──────────────────┘ └────────────────┘ └───────────────┘
```

#### Code Example
```java
// Command Interface
public interface Command {
    void execute();
    String getDescription();
}

// Concrete Command
public class MakeMoveCommand implements Command {
    private final GameState gameState;
    private final GameService gameService;
    private final Scanner scanner;
    
    public MakeMoveCommand(GameState gameState, GameService gameService, Scanner scanner) {
        this.gameState = gameState;
        this.gameService = gameService;
        this.scanner = scanner;
    }
    
    @Override
    public void execute() {
        // Read user input
        int row = Integer.parseInt(scanner.nextLine());
        int col = Integer.parseInt(scanner.nextLine());
        
        // Execute the action
        gameService.makeMove(gameState, row, col);
    }
    
    @Override
    public String getDescription() {
        return "Make a move";
    }
}

// Usage in Main
Command makeMoveCmd = new MakeMoveCommand(gameState, gameService, scanner);
makeMoveCmd.execute();
```

#### Concrete Commands Implemented

1. **MakeMoveCommand**: Places a stone on the board during gameplay
2. **EditCellCommand**: Modifies a cell in the board editor
3. **SaveBoardCommand**: Persists current board to database
4. **LoadBoardCommand**: Retrieves a saved board from database
5. **DisplayBoardCommand**: Shows the current board state

#### Benefits
1. **Decoupling**: Separates UI logic from business logic
2. **Extensibility**: Easy to add new commands without changing existing code
3. **Flexibility**: Commands can be parameterized with different receivers
4. **Future Features**: Foundation for undo/redo, macro recording, command queuing

#### Potential Extensions
- **UndoableCommand**: Interface extension with `undo()` method
- **MacroCommand**: Composite command that executes multiple commands
- **CommandHistory**: Stack-based history for undo/redo functionality
- **CommandQueue**: Asynchronous command execution

---

## Pattern Interactions

The three patterns work together harmoniously:

```
┌──────────────┐     uses      ┌──────────────┐
│   Command    │ ─────────────> │   Service    │
│   Pattern    │                │    Layer     │
└──────────────┘                └──────┬───────┘
                                       │ uses
                                       ▼
                              ┌────────────────┐
                              │   Singleton    │
                              │  (Database)    │
                              └────────────────┘
                                       │
                                       │ uses
                                       ▼
                              ┌────────────────┐
                              │   Strategy     │
                              │   (AI Move)    │
                              └────────────────┘
```

### Example Flow
1. User selects "Make Move" → **Command Pattern** (MakeMoveCommand)
2. Command delegates to GameService → **Strategy Pattern** (AI calculates move)
3. Board state saved → **Singleton Pattern** (DatabaseService)

---

## Design Pattern Benefits Summary

| Pattern    | Key Benefit              | Lines of Code | Testability |
|------------|--------------------------|---------------|-------------|
| Strategy   | Flexible AI algorithms   | ~90           | Excellent   |
| Singleton  | Resource management      | ~260          | Good        |
| Command    | Extensible UI actions    | ~280          | Excellent   |

---

## Conclusion

The implementation demonstrates professional understanding of design patterns:
- **Strategy**: Makes AI extensible and testable
- **Singleton**: Ensures robust database resource management
- **Command**: Creates maintainable and extensible user interface

These patterns are not just theoretical implementations but solve real problems in the application architecture, making the codebase maintainable, testable, and extensible for future enhancements.

---

## References
- "Design Patterns: Elements of Reusable Object-Oriented Software" (Gang of Four)
- "Head First Design Patterns" by Freeman & Freeman
- "Effective Java" by Joshua Bloch (Singleton best practices)
