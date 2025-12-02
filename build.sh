#!/bin/bash
# Gomoku Game - Build and Run Script for Linux/Mac
# This script helps compile, test, and run the Gomoku game

echo "========================================"
echo "   Gomoku Game - Build Script"
echo "========================================"
echo

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed or not in PATH"
    echo "Please install Maven from https://maven.apache.org/download.cgi"
    echo
    exit 1
fi

echo "Maven found!"
echo

# Show menu
show_menu() {
    echo
    echo "Select an option:"
    echo "1. Clean and compile project"
    echo "2. Run all tests"
    echo "3. Package JAR file"
    echo "4. Run the game"
    echo "5. Generate JavaDoc"
    echo "6. Full build (clean, compile, test, package)"
    echo "7. Exit"
    echo
}

while true; do
    show_menu
    read -p "Enter your choice (1-7): " choice
    
    case $choice in
        1)
            echo
            echo "========================================"
            echo "Compiling project..."
            echo "========================================"
            mvn clean compile
            if [ $? -ne 0 ]; then
                echo "Compilation failed!"
            else
                echo
                echo "Compilation successful!"
            fi
            read -p "Press Enter to continue..."
            ;;
        2)
            echo
            echo "========================================"
            echo "Running tests..."
            echo "========================================"
            mvn test
            if [ $? -ne 0 ]; then
                echo "Tests failed!"
            else
                echo
                echo "All tests passed!"
            fi
            read -p "Press Enter to continue..."
            ;;
        3)
            echo
            echo "========================================"
            echo "Packaging JAR file..."
            echo "========================================"
            mvn package
            if [ $? -ne 0 ]; then
                echo "Packaging failed!"
            else
                echo
                echo "JAR file created: target/gomoku-game-1.0.0.jar"
            fi
            read -p "Press Enter to continue..."
            ;;
        4)
            echo
            echo "========================================"
            echo "Running Gomoku Game..."
            echo "========================================"
            echo
            
            # Check if JAR exists, if not build it
            if [ ! -f "target/gomoku-game-1.0.0.jar" ]; then
                echo "JAR file not found. Building project first..."
                mvn package -DskipTests
                if [ $? -ne 0 ]; then
                    echo "Build failed!"
                    read -p "Press Enter to continue..."
                    continue
                fi
            fi
            
            java -jar target/gomoku-game-1.0.0.jar
            ;;
        5)
            echo
            echo "========================================"
            echo "Generating JavaDoc..."
            echo "========================================"
            mvn javadoc:javadoc
            if [ $? -ne 0 ]; then
                echo "JavaDoc generation failed!"
            else
                echo
                echo "JavaDoc generated in: target/site/apidocs/index.html"
            fi
            read -p "Press Enter to continue..."
            ;;
        6)
            echo
            echo "========================================"
            echo "Full build: clean, compile, test, package"
            echo "========================================"
            mvn clean package
            if [ $? -ne 0 ]; then
                echo "Build failed!"
            else
                echo
                echo "Full build successful!"
                echo "JAR file: target/gomoku-game-1.0.0.jar"
            fi
            read -p "Press Enter to continue..."
            ;;
        7)
            echo
            echo "Goodbye!"
            exit 0
            ;;
        *)
            echo "Invalid choice. Please try again."
            ;;
    esac
done
