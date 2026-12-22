@echo off
REM Set JAVA_HOME if needed, then run Maven. Adjust Maven path if different.
set JAVA_HOME=C:\Program Files\Java\jdk-27
set PATH=%JAVA_HOME%\bin;C:\Users\leela\Downloads\apache-maven-3.10.3-bin\apache-maven-3.10.3\bin;%PATH%
cd /d "%~dp0"
mvn spring-boot:run
pause
