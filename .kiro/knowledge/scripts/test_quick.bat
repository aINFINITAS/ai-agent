@echo off
REM Quick test script - Kiem tra va test LanceDB

set PROJECT_ROOT=%~dp0..\..\..\

echo ========================================
echo LanceDB Quick Test
echo ========================================
echo.

echo [1/3] Kiem tra status...
python "%PROJECT_ROOT%scripts\status.py"
echo.

echo [2/3] Test tim kiem: "payment processing"
python "%PROJECT_ROOT%scripts\search.py" "payment processing" --limit 3
echo.

echo [3/3] Test tim kiem: "order placement"
python "%PROJECT_ROOT%scripts\search.py" "order placement" --limit 3
echo.

echo ========================================
echo Test hoan tat!
echo ========================================
pause
