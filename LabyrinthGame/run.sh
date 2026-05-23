#!/bin/bash
# Build and run the Labyrinth Game
set -e

echo "=== Labyrinth Game Build Script ==="
mkdir -p out

echo "Compiling..."
javac -sourcepath src -d out $(find src -name "*.java")

echo "Running..."
java -cp out Main
