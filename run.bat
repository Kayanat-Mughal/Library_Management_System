@echo off
echo =================================
echo  LIBRARY MANAGEMENT SYSTEM
echo =================================
echo.

echo Step 1: Setting up...
mkdir data 2>nul

echo Step 2: Creating sample data files...
echo 978-3-16-148410-0,The Great Gatsby,F. Scott Fitzgerald,Classic,1925,5,5 > data\books.txt
echo 978-0-7432-7356-5,To Kill a Mockingbird,Harper Lee,Fiction,1960,3,3 >> data\books.txt

echo Step 3: Compiling...
javac -d . src/model/*.java
javac -d . src/exceptions/*.java
javac -d . src/filehandler/*.java
javac -d . src/cli/*.java
javac -d . src/gui/*.java
javac -d . src/Main.java

if %errorlevel% equ 0 (
    echo.
    echo ✓ COMPILATION SUCCESSFUL!
    echo.
    echo Step 4: Running...
    echo.
    java Main
) else (
    echo.
    echo ✗ COMPILATION FAILED!
    echo Check the error above.
)

pause