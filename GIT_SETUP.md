# Git Setup Instructions

## Initialize Git Repository

Since Git may not be available in your PATH during automated setup, here are the manual steps to initialize version control:

### Step 1: Install Git (if not installed)
Download and install from: https://git-scm.com/downloads

### Step 2: Open Terminal/Command Prompt
Navigate to the project directory:
```bash
cd c:\Users\USER\OneDrive\Documents\Gomoku
```

### Step 3: Initialize Repository
```bash
git init
```

### Step 4: Configure Git (First Time Only)
```bash
git config --global user.name "Your Name"
git config --global user.email "your.email@example.com"
```

### Step 5: Add All Files
```bash
git add .
```

### Step 6: Create Initial Commit
```bash
git commit -m "Initial commit: Complete Gomoku game implementation

- Implemented Gomoku game with AI opponent
- Added board editor with save/load functionality
- Integrated H2 SQL database for persistence
- Implemented 3 design patterns (Strategy, Singleton, Command)
- Added comprehensive JUnit tests (60+ test cases)
- Included SLF4J logging throughout application
- Created full JavaDoc documentation
- Set up Maven build system
"
```

### Step 7: View Status
```bash
git status
```

### Step 8: View Commit History
```bash
git log
```

## Git Ignore Configuration

The `.gitignore` file is already configured to exclude:
- Build artifacts (`target/`)
- IDE files (`.idea/`, `.vscode/`, etc.)
- Database files (`*.mv.db`)
- Log files (`*.log`)
- Compiled classes (`*.class`)

## Useful Git Commands

### Check Status
```bash
git status
```

### View Changes
```bash
git diff
```

### Add Specific Files
```bash
git add src/main/java/com/gomoku/Main.java
```

### Commit Changes
```bash
git commit -m "Description of changes"
```

### View History
```bash
git log --oneline
```

### View Branches
```bash
git branch
```

### Create New Branch
```bash
git checkout -b feature-name
```

### Switch Branches
```bash
git checkout main
```

## Recommended Commit Structure

For future development, use clear commit messages:

```bash
# Feature additions
git commit -m "feat: Add new AI strategy (MinMax)"

# Bug fixes
git commit -m "fix: Correct win detection for diagonal lines"

# Documentation
git commit -m "docs: Update README with new features"

# Tests
git commit -m "test: Add tests for board serialization"

# Refactoring
git commit -m "refactor: Improve database connection handling"
```

## Git Workflow for Development

1. **Make Changes**
   ```bash
   # Edit files
   ```

2. **Check Status**
   ```bash
   git status
   ```

3. **Stage Changes**
   ```bash
   git add .
   # or for specific files:
   git add src/main/java/com/gomoku/service/GameService.java
   ```

4. **Commit Changes**
   ```bash
   git commit -m "Description of what changed"
   ```

5. **View History**
   ```bash
   git log --oneline --graph
   ```

## Remote Repository Setup (Optional)

If you want to push to GitHub/GitLab:

### GitHub
```bash
# Create repository on GitHub first, then:
git remote add origin https://github.com/yourusername/gomoku.git
git branch -M main
git push -u origin main
```

### GitLab
```bash
# Create repository on GitLab first, then:
git remote add origin https://gitlab.com/yourusername/gomoku.git
git branch -M main
git push -u origin main
```

## Verifying Git Setup

After initialization, verify:

```bash
# Check Git version
git --version

# Check repository status
git status

# View configured remotes (if any)
git remote -v

# View commit history
git log
```

## Files Already Configured

✅ `.gitignore` - Excludes build artifacts and temporary files
✅ `README.md` - Main documentation
✅ Source code - All properly organized
✅ Tests - Complete test suite
✅ Build files - Maven and scripts

## Project Structure for Git

Your repository will include:

```
gomoku/
├── .git/                  (Git metadata - created by git init)
├── .gitignore             (Ignore rules - already created)
├── README.md              (Documentation)
├── QUICKSTART.md          (Setup guide)
├── DESIGN_PATTERNS.md     (Pattern documentation)
├── PROJECT_SUMMARY.md     (Complete summary)
├── pom.xml                (Maven configuration)
├── build.bat              (Windows build script)
├── build.sh               (Linux/Mac build script)
└── src/                   (Source code)
    ├── main/java/...      (Application code)
    ├── main/resources/... (Configuration)
    └── test/java/...      (Test code)
```

## Common Git Issues and Solutions

### Issue: "git: command not found"
**Solution**: Install Git from https://git-scm.com/downloads and add to PATH

### Issue: "Author identity unknown"
**Solution**: Configure user name and email:
```bash
git config user.name "Your Name"
git config user.email "your@email.com"
```

### Issue: "Nothing added to commit"
**Solution**: Stage your changes first:
```bash
git add .
```

### Issue: Large files warning
**Solution**: Already handled by `.gitignore` - database and log files excluded

## Submission Checklist

Before submitting to Git:

- [x] All code compiles without errors
- [x] All tests pass (`mvn test`)
- [x] Documentation is complete
- [x] `.gitignore` is configured
- [x] Code is properly formatted
- [x] No sensitive data in repository
- [x] JavaDoc is generated

## Complete Setup Verification

Run these commands to verify everything:

```bash
# 1. Check Git
git --version

# 2. Initialize repository
git init

# 3. Check status
git status

# 4. Add all files
git add .

# 5. Check what will be committed
git status

# 6. Commit
git commit -m "Initial commit: Gomoku game implementation"

# 7. Verify commit
git log

# 8. Build project
mvn clean package

# 9. Run tests
mvn test

# 10. Run application
java -jar target/gomoku-game-1.0.0.jar
```

## Git Repository Ready!

Once you complete these steps:
✅ Git repository initialized
✅ All files tracked
✅ Initial commit created
✅ Ready for development or submission

---

**Note**: This Git setup is optional but recommended for version control and submission. The project works perfectly without Git initialization.
