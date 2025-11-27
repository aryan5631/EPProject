@echo off
echo Compiling ToDo List Management System...
if not exist bin mkdir bin
javac -d bin src/model/*.java src/util/*.java src/service/*.java src/main/*.java
if %errorlevel% equ 0 (
    echo Compilation successful!
    echo Run the application using: run.bat
) else (
    echo Compilation failed!
)
pause
