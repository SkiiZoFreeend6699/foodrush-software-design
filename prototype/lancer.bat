@echo off
rem Compile et lance le prototype FoodRush (Java 17+) : une fenetre graphique s'ouvre.
cd /d "%~dp0"
where javac >nul 2>nul
if errorlevel 1 (
  echo Java introuvable : installez un JDK 17 ou plus recent.
  pause
  exit /b 1
)
if exist out rmdir /s /q out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
set ERREUR=%errorlevel%
del sources.txt
if not %ERREUR%==0 (
  echo Erreur de compilation.
  pause
  exit /b 1
)
rem javaw = Java sans console ; start = le cmd se ferme sans attendre la fin de l'appli
start "" javaw -cp out Main
