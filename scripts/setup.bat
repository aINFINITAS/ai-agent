@echo off
REM Setup script for LanceDB Semantic Search on Windows

echo ========================================
echo LanceDB Semantic Search Setup
echo ========================================
echo.

echo Checking Python installation...
python --version >nul 2>&1
if errorlevel 1 (
    echo Error: Python not found. Please install Python 3.8 or later.
    pause
    exit /b 1
)

echo Python found!
echo.

echo Installing dependencies...
echo This may take several minutes on first run...
echo.

python -m pip install --upgrade pip
pip install -r scripts\requirements.txt

if errorlevel 1 (
    echo.
    echo Error: Failed to install dependencies.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Next steps:
echo   1. Run ingestion: python scripts\ingest.py
echo   2. Test search: python scripts\search.py "your query"
echo   3. Run tests: python scripts\test_search.py
echo.

pause
