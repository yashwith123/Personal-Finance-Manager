@echo off
REM Build and run script for Windows (cmd). Expects JFreeChart JARs in lib\
SETLOCAL ENABLEDELAYEDEXPANSION

REM Find jfreechart jars
set JARS=
for %%f in (lib\*.jar) do (
  if defined JARS (
    set JARS=!JARS!;%%f
  ) else (
    set JARS=%%f
  )
)

nIF "%JARS%"=="" (
  echo No jars found in lib\. Please download jfreechart and place the JARs in the lib\ folder.
  echo Recommended: jfreechart-1.5.4.jar and jcommon-1.0.23.jar
  echo Example download: https://www.jfree.org/jfreechart/
  exit /b 1
)

necho Compiling sources with classpath: %JARS%
javac -d out -cp %JARS% @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  exit /b 1
)
echo Running application...
java -cp out;%JARS% financemanager.App
