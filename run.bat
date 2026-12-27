@echo off
rem Lance le microservice (port 8086) - logs dans logs.txt
title tp8_restcontroller
cd /d "%~dp0"
set "JAVA_HOME=C:\Users\HP\.jdks\openjdk-21.0.2"
powershell -NoProfile -ExecutionPolicy Bypass -Command "& \"$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9.14\db91789b\bin\mvn.cmd\" -o spring-boot:run 2>&1 | Tee-Object -FilePath logs.txt"
pause
