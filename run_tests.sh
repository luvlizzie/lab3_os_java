#!/bin/bash

echo "=== Threads Lab3 - Java Test Runner ==="
echo "Version 1.0"
echo "======================================="

# Clean previous build
rm -rf build
mkdir build

# Download JUnit if not present
if [ ! -f lib/junit-platform-console-standalone-1.9.2.jar ]; then
    echo "Downloading JUnit..."
    mkdir -p lib
    cd lib
    curl -L -o junit-platform-console-standalone-1.9.2.jar \
        https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.9.2/junit-platform-console-standalone-1.9.2.jar
    cd ..
fi

# Compile Java files
echo "Compiling Java sources..."
javac -d build -cp ".:lib/*" src/*.java

# Compile tests
echo "Compiling tests..."
javac -d build -cp "build:lib/*" tests/*.java

# Run tests
echo -e "\n=== Running Tests ===\n"
java -cp "build:lib/*" org.junit.platform.console.ConsoleLauncher --scan-classpath

echo -e "\n=== Test Summary ==="
echo "Date: $(date)"