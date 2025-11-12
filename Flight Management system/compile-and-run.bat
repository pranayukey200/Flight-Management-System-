@echo off
REM Compile and run the IOOPproject using available Java
REM This script compiles for Java 21 compatibility and packages into a JAR

setlocal enabledelayedexpansion

set OUTPUT_DIR=out
set JAR_NAME=IOOPproject.jar
set MAIN_CLASS=com.flightapp.Main

if exist %OUTPUT_DIR% (
    echo Cleaning %OUTPUT_DIR%...
    rmdir /s /q %OUTPUT_DIR%
)

mkdir %OUTPUT_DIR%
echo Compiling all Java files with javac --release 17...

REM Find and compile all .java files (including utils)
javac --release 17 -encoding UTF-8 -d %OUTPUT_DIR% src/com/flightapp/*.java src/com/flightapp/utils/*.java src/com/flightapp/dao/*.java src/com/flightapp/handlers/*.java src/com/flightapp/models/*.java 2>compile.log

if errorlevel 1 (
    echo Compilation failed. See compile.log for details.
    type compile.log
    pause
    exit /b 1
)

echo Compilation successful!

REM Create JAR
cd %OUTPUT_DIR%
jar cfe %JAR_NAME% %MAIN_CLASS% com/
cd ..

if errorlevel 1 (
    echo JAR creation failed.
    pause
    exit /b 1
)

echo JAR created: %OUTPUT_DIR%\%JAR_NAME%
echo.
echo Running application with MySQL driver...
echo.

java -cp "%OUTPUT_DIR%\%JAR_NAME%;libs\mysql-connector-java.jar" %MAIN_CLASS%

pause
