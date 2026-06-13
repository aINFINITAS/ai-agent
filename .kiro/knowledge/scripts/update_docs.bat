@echo off
REM Quick script to update knowledge base after adding/editing docs

set PROJECT_ROOT=%~dp0..\..\..\

echo ========================================
echo Update Knowledge Base Index
echo ========================================
echo.

echo This will rebuild the search index to include new/updated documentation.
echo.

REM Check current status
echo Current status:
python "%PROJECT_ROOT%scripts\status.py"
echo.

REM Confirm
set /p CONFIRM="Rebuild index now? [y/N]: "
if /i not "%CONFIRM%"=="y" (
    echo Cancelled.
    pause
    exit /b 0
)

echo.
echo Rebuilding index...
echo.

REM Rebuild
python "%PROJECT_ROOT%scripts\rebuild.py"

echo.
echo ========================================
echo Update Complete!
echo ========================================
echo.
echo Next steps:
echo 1. Test search: python scripts\agent_search.py "your query"
echo 2. Or use in Kiro: "Search the knowledge base for..."
echo.

pause
