@echo off
echo === Labyrinth Game Build Script ===
if not exist out mkdir out

echo Compiling...
for /r src %%f in (*.java) do set SOURCES=!SOURCES! "%%f"
javac -sourcepath src -d out %SOURCES%

echo Running...
java -cp out Main
pause
