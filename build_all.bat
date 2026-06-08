@echo off
echo ========================================
echo Female Cab Service - Complete Build
echo ========================================
echo.

cd /d O:\FemaleCabService

echo Cleaning bin folder...
if exist bin rmdir /s /q bin
mkdir bin
echo.

echo Step 1: Compiling Models...
javac -cp "lib\mysql-connector-j-8.0.33.jar" -d bin src\main\java\com\femalecab\models\*.java
if %errorlevel% neq 0 ( echo Models compilation failed! & pause & exit /b )
echo Models compiled successfully!
echo.

echo Step 2: Compiling Database...
javac -cp "lib\mysql-connector-j-8.0.33.jar" -d bin src\main\java\com\femalecab\database\DatabaseConnection.java
if %errorlevel% neq 0 ( echo Database compilation failed! & pause & exit /b )
echo Database compiled successfully!
echo.

echo Step 3: Compiling Utils...
javac -cp "lib\mysql-connector-j-8.0.33.jar" -d bin src\main\java\com\femalecab\utils\SessionManager.java
if %errorlevel% neq 0 ( echo Utils compilation failed! & pause & exit /b )
echo Utils compiled successfully!
echo.

echo Step 4: Compiling DAO...
javac -cp "bin;lib\mysql-connector-j-8.0.33.jar" -d bin src\main\java\com\femalecab\dao\*.java
if %errorlevel% neq 0 ( echo DAO compilation failed! & pause & exit /b )
echo DAO compiled successfully!
echo.

echo Step 5: Compiling GUI...
javac -cp "bin;lib\mysql-connector-j-8.0.33.jar" -d bin src\main\java\com\femalecab\gui\*.java
if %errorlevel% neq 0 ( echo GUI compilation failed! & pause & exit /b )
echo GUI compiled successfully!
echo.

echo ========================================
echo Build Complete! Starting Application...
echo ========================================
echo.
java -cp "bin;lib\mysql-connector-j-8.0.33.jar" com.femalecab.gui.LoginFrame

if errorlevel 1 (
    echo.
    echo Application failed to start!
    pause
)