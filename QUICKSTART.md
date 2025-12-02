# Quick Start Guide - Gomoku Game

## Prerequisites
- **Java JDK 11 or higher** - [Download](https://adoptium.net/)
- **Apache Maven 3.x** - [Download](https://maven.apache.org/download.cgi)
- **Git** (optional, for version control) - [Download](https://git-scm.com/)

## Installation Steps

### 1. Verify Java Installation
```bash
java -version
```
You should see Java 11 or higher.

### 2. Verify Maven Installation
```bash
mvn -version
```
You should see Maven 3.x or higher.

### 3. Build the Project

#### Windows:
Double-click `build.bat` or run:
```cmd
build.bat
```
Then select option 6 (Full build)

#### Linux/Mac:
```bash
chmod +x build.sh
./build.sh
```
Then select option 6 (Full build)

#### Manual Maven Commands:
```bash
# Full build with tests
mvn clean package

# Build without tests (faster)
mvn clean package -DskipTests
```

## Running the Game

### Option 1: Using Build Script (Recommended)
- Windows: Run `build.bat` → Select option 4
- Linux/Mac: Run `./build.sh` → Select option 4

### Option 2: Direct JAR Execution
```bash
java -jar target/gomoku-game-1.0.0.jar
```

### Option 3: Using Maven
```bash
mvn exec:java -Dexec.mainClass="com.gomoku.Main"
```

## Testing the Project

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=BoardServiceTest
mvn test -Dtest=GameServiceTest
mvn test -Dtest=DatabaseServiceTest
```

### View Test Results
After running tests, check:
- Console output for summary
- `target/surefire-reports/` for detailed reports

## Project Structure Overview

```
Gomoku/
├── src/main/java/com/gomoku/
│   ├── Main.java              # Application entry point
│   ├── command/               # Command pattern (UI actions)
│   ├── model/                 # Domain models
│   ├── service/               # Business logic
│   └── strategy/              # AI strategies
├── src/test/java/             # JUnit tests
├── pom.xml                    # Maven configuration
├── build.bat                  # Windows build script
├── build.sh                   # Linux/Mac build script
└── README.md                  # Full documentation
```

## Playing the Game

### Starting a New Game
1. Select "Play Game" from main menu
2. Enter your name
3. Configure board size (or use defaults: 15x15)
4. Set win condition (default: 5 in a row)

### Making Moves
- Enter row number (0-based)
- Enter column number (0-based)
- Example: Row 7, Column 5 places your stone at position (7, 5)

### Winning the Game
- Get 5 consecutive stones (horizontal, vertical, or diagonal)
- AI uses random move selection

### Using the Board Editor
1. Select "Board Editor" from main menu
2. Create new board or load existing
3. Edit individual cells
4. Save board to database
5. Load saved boards for gameplay

## Common Commands

```bash
# Clean all build artifacts
mvn clean

# Compile only
mvn compile

# Run tests only
mvn test

# Package without tests
mvn package -DskipTests

# Generate JavaDoc
mvn javadoc:javadoc

# View JavaDoc
# Open: target/site/apidocs/index.html
```

## Troubleshooting

### "mvn: command not found"
- Maven is not installed or not in PATH
- Install Maven and add to system PATH
- Restart terminal after installation

### "JAVA_HOME not set"
- Set JAVA_HOME environment variable to JDK installation directory
- Windows: `set JAVA_HOME=C:\Program Files\Java\jdk-11`
- Linux/Mac: `export JAVA_HOME=/usr/lib/jvm/java-11`

### Tests Failing
- Ensure H2 database can write to project directory
- Check logs in `gomoku_game.log`
- Run with: `mvn test -X` for debug output

### Database Issues
- Delete `gomoku_db.mv.db` file and restart
- Database is recreated automatically on next run

## Git Setup (Optional)

If you want to use version control:

```bash
# Initialize repository (if not done)
git init

# Add all files
git add .

# First commit
git commit -m "Initial commit: Gomoku game implementation"

# View status
git status
```

## Next Steps

1. **Read full documentation**: See `README.md`
2. **Study design patterns**: See `DESIGN_PATTERNS.md`
3. **Explore code**: Start with `Main.java`
4. **Run tests**: Execute `mvn test`
5. **Play the game**: Run `build.bat` or `build.sh`

## Key Features

✓ 2-player gameplay (Human vs AI)
✓ Board editor with save/load
✓ SQL database persistence
✓ Comprehensive logging
✓ 60+ JUnit tests
✓ 3 design patterns demonstrated
✓ Full JavaDoc documentation

## Support

For issues or questions:
1. Check `README.md` for detailed documentation
2. Review `DESIGN_PATTERNS.md` for pattern explanations
3. Examine test files for usage examples
4. Check log file: `gomoku_game.log`

---

**Ready to play?** Run the game and enjoy Gomoku!

Windows: `build.bat` → Option 4
Linux/Mac: `./build.sh` → Option 4
