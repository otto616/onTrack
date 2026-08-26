@echo off
cd /d "%~dp0"
if not exist "uploads" mkdir "uploads"
start "" explorer "%~dp0uploads"
