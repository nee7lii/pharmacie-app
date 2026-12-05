@echo off
setlocal EnableExtensions EnableDelayedExpansion
cd /d "%~dp0"

where java >nul 2>&1
if errorlevel 1 (
  echo ERROR: Java is not installed or not on PATH.
  echo Install JDK 17 or newer, then reopen Command Prompt.
  exit /b 1
)
where javac >nul 2>&1
if errorlevel 1 (
  echo ERROR: javac is missing. Install a JDK, not just a JRE.
  exit /b 1
)
if not exist "db.properties" (
  echo ERROR: db.properties is missing.
  echo Copy db.properties.example to db.properties and configure MySQL locally.
  exit /b 1
)
dir /b "lib\mysql-connector-j-*.jar" >nul 2>&1
if errorlevel 1 (
  echo ERROR: MySQL Connector/J jar is missing from the lib folder.
  exit /b 1
)
if not exist "out" mkdir "out"
set "SOURCES=%TEMP%\pharmacare_sources_%RANDOM%_%RANDOM%.txt"
for /r "src" %%F in (*.java) do (
    set "JAVA_FILE=%%~fF"
    set "JAVA_FILE=!JAVA_FILE:\=/!"
    >>"%SOURCES%" echo "!JAVA_FILE!"
)
if not exist "%SOURCES%" (
  echo ERROR: No Java source files found in src.
  exit /b 1
)

javac -encoding UTF-8 -cp "lib/*" -d "out" @"%SOURCES%"
set "RESULT=%ERRORLEVEL%"
del "%SOURCES%" >nul 2>&1
if not "%RESULT%"=="0" exit /b %RESULT%

java -cp "out;lib/*" pharmacie.SetupAdmin
exit /b %ERRORLEVEL%
